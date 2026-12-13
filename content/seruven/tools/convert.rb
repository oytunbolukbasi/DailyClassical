# Converts the Serüven drafts (content/drafts/seruven/*.md) into
# content/seruven/<composer>.yaml and content/seruven/myths.yaml.
#
# Usage: ruby content/seruven/tools/convert.rb [composer ...]
#
# Only reader-facing cards are kept. Illustration prompts, word counts,
# notes, open points and claim tables are dropped. Moment titles exist in
# the drafts only in English; the TR/DE titles come from tools/titles.yaml.
# Manual image decisions (cards the parser can't resolve) are in
# tools/overrides.yaml.
Encoding.default_external = Encoding::UTF_8
Encoding.default_internal = Encoding::UTF_8
require 'yaml'
require 'json'

ROOT = File.expand_path('../../..', __dir__)
DRAFTS = File.join(ROOT, 'content/drafts/seruven')
OUT = File.join(ROOT, 'content/seruven')
TOOLS = File.join(OUT, 'tools')
LOCALES = %w[en tr de].freeze
LOC_LABEL = { 'EN' => 'en', 'TR' => 'tr', 'DE' => 'de' }.freeze
LISTEN_TAIL = /\s*(Listen now|Şimdi dinle|Jetzt hören)\s*›\s*\z/

def load_yaml(name)
  p = File.join(TOOLS, name)
  File.exist?(p) ? (YAML.load_file(p) || {}) : {}
end

HOOKS = JSON.parse(File.read(File.join(ROOT, 'design/quiz-seruven/hooks/hooks.json'))).to_h { |h| [h['id'], h] }
TITLES = load_yaml('titles.yaml')
IMAGE_OVERRIDES = load_yaml('overrides.yaml')['images'] || {}

$warnings = []
def warn!(msg) = $warnings << msg

# ---------- markdown structure ----------

# Splits a card body into top-level bullets: [{label:, text:, sub: [lines]}].
def bullets(lines)
  out = []
  in_code = false
  lines.each do |l|
    if l.strip.start_with?('```')
      in_code = !in_code
      out.last[:sub] << l if out.last
      next
    end
    if !in_code && (m = l.match(/\A- \*\*(.+?)\*\*\s*(.*)\z/))
      label = m[1].sub(/:\z/, '').strip
      rest = m[2].sub(/\A:\s*/, '')
      out << { label: label, text: rest, sub: [] }
    elsif out.last
      out.last[:sub] << l
    end
  end
  out
end

# Locale text lines: first line + indented continuation lines (not nested bullets).
def locale_lines(b)
  lines = [b[:text]]
  b[:sub].each do |l|
    break if l =~ /\A\s+- /
    s = l.strip
    next if s.empty?
    lines << s
  end
  lines.map(&:strip).reject(&:empty?)
end

def parse_file(path)
  lines = File.read(path).lines.map(&:chomp)
  moments = []
  cur = nil
  card = nil
  lines.each do |l|
    if (m = l.match(/\A## ([A-Z])\. (.+)\z/))
      cur = { letter: m[1], heading: m[2], cards: [], intro: [] }
      moments << cur
      card = nil
    elsif l =~ /\A## /
      cur = nil; card = nil # "## Sources" and anything after it
    elsif cur && (m = l.match(/\A### ([A-Z])(\d+) · (.+)\z/))
      card = { id: "#{m[1]}#{m[2]}", kind_raw: m[3].strip, lines: [] }
      cur[:cards] << card
    elsif cur && l =~ /\A### /
      card = nil
    elsif cur && l =~ /\A---\s*\z/
      card = nil
    elsif card
      card[:lines] << l
    elsif cur
      cur[:intro] << l
    end
  end
  moments
end

# ---------- status ----------

# A card's status is the weakest one its status line gives to any claim on
# the card ("D for X. P for Y" -> P; "D/P" -> P; "P/L" -> L), so a card that
# tells a legend keeps L.
RANK = { 'D' => 0, 'P' => 1, 'L' => 2 }.freeze
def status_of(text)
  return nil if text.nil?
  t = text.strip
  return nil if t.empty? || t.start_with?('–', '-')
  found = []
  if (m = t.match(/\A\*{0,2}([DPL](?:\s*\/\s*[DPL])*)\*{0,2}(?=[\s.,:;(–]|\z)/))
    found.concat(m[1].scan(/[DPL]/))
  end
  t.scan(/(?<![\w’'])\*{0,2}([DPL](?:\/[DPL])*)\*{0,2} for\b/) { |(x)| found.concat(x.scan(/[DPL]/)) }
  return nil if found.empty?
  found.max_by { |s| RANK[s] }
end

# ---------- images ----------

PD_URL = 'https://creativecommons.org/publicdomain/mark/1.0/'
LICENSES = [
  [/CC BY-SA 3\.0 AT/, 'CC BY-SA 3.0 AT', 'https://creativecommons.org/licenses/by-sa/3.0/at/'],
  [/CC BY-SA 4\.0/, 'CC BY-SA 4.0', 'https://creativecommons.org/licenses/by-sa/4.0/'],
  [/CC BY-SA 3\.0/, 'CC BY-SA 3.0', 'https://creativecommons.org/licenses/by-sa/3.0/'],
  [/CC BY-SA 2\.5/, 'CC BY-SA 2.5', 'https://creativecommons.org/licenses/by-sa/2.5/'],
  [/CC BY-SA 2\.0/, 'CC BY-SA 2.0', 'https://creativecommons.org/licenses/by-sa/2.0/'],
  [/CC BY 4\.0/, 'CC BY 4.0', 'https://creativecommons.org/licenses/by/4.0/'],
  [/CC BY 3\.0/, 'CC BY 3.0', 'https://creativecommons.org/licenses/by/3.0/'],
  [/CC BY 2\.5/, 'CC BY 2.5', 'https://creativecommons.org/licenses/by/2.5/'],
  [/CC BY 2\.0/, 'CC BY 2.0', 'https://creativecommons.org/licenses/by/2.0/'],
  [/CC0/, 'CC0', 'https://creativecommons.org/publicdomain/zero/1.0/'],
  [/\bPD\b|[Pp]ublic domain|PD-|[Nn]o known copyright restrictions|Rechtenvrij|No restrictions/, 'PD', PD_URL]
].freeze

def license_for(text)
  LICENSES.each { |re, name, url| return [name, url] if text =~ re }
  nil
end

URL_RE = %r{https://commons\.wikimedia\.org/wiki/File:[^\s]+}
def clean_url(u)
  u = u.sub(/[.,;:’”]+\z/, '')
  u = u.sub(/\)\z/, '') while u.end_with?(')') && u.count('(') < u.count(')')
  u.sub(/[.,;:]+\z/, '')
end

def plain(s) = s.gsub(/\*\*?/, '').gsub('`', '').strip

# Images table rows at the end of a file: url => {use:, licence:}
def image_table(path)
  rows = {}
  File.read(path).each_line do |l|
    next unless l.start_with?('|')
    cells = l.split('|').map(&:strip)[1..]
    next unless cells && cells[0] && (u = cells[0][URL_RE])
    rows[clean_url(u)] = { use: cells[1].to_s, licence: cells[2].to_s }
  end
  rows
end

# All commons URLs mentioned in a card with the text before each and the line.
def refs_in(card)
  out = []
  card[:lines].each do |l|
    l.scan(/(.{0,200}?)(#{URL_RE})/) { |pre, u| out << [plain(pre), clean_url(u), l] }
  end
  out
end

DO_NOT_USE = /do not use|not to use|don’t use|reference only|not used\b/i

def build_image(card, moment_cards, table, ctx)
  ov = IMAGE_OVERRIDES[ctx]
  return nil if ov == 'skip'
  return ov if ov.is_a?(Hash)
  vb = card[:bullets].find { |b| b[:label] =~ /\AVisual – (ARCHIVE|APP)/ }
  return nil unless vb
  kind = vb[:label][/ARCHIVE|APP/]
  body = ([vb[:text]] + vb[:sub].map(&:strip)).join(' ').strip
  return nil if body =~ /\A(none|no image)\b/i
  url_m = body.match(URL_RE)
  url = url_m && clean_url(url_m[0])
  desc = url_m ? body[0...url_m.begin(0)] : body
  after = url_m ? body[url_m.end(0)..] : body
  ref_line = nil
  if url.nil? && kind == 'ARCHIVE' && (see = body.match(/\(see ([A-Z]\d+)/))
    desc = body[0...see.begin(0)]
    target = moment_cards.find { |c| c[:id] == see[1] }
    cands = target ? refs_in(target) : []
    tab = table.select { |_, r| r[:use] =~ /\b#{card[:id]}\b/ }.keys
    if tab.size == 1
      url = tab.first
    elsif cands.size == 1
      url = cands.first[1]
    elsif cands.size > 1
      words = plain(desc).downcase.scan(/[[:alpha:]]{4,}/).uniq
      best = cands.max_by { |pre, u, _| words.count { |w| (pre + ' ' + u).downcase.include?(w) } }
      url = best[1]
      warn!("#{ctx}: image picked by word match from #{see[1]} refs: #{url}")
    end
    ref_line = cands.find { |_, u, _| u == url }&.last
  end
  if url.nil?
    warn!("#{ctx}: #{kind} visual without URL, skipped: #{body[0, 110]}") if kind == 'ARCHIVE'
    return nil
  end
  row = table[url]
  if row && row[:use] =~ DO_NOT_USE && row[:use] !~ /\b#{card[:id]}\b/
    warn!("#{ctx}: image table marks #{url} as #{row[:use]}; skipped")
    return nil
  end
  if desc =~ DO_NOT_USE
    warn!("#{ctx}: visual text says do-not-use before URL; skipped")
    return nil
  end
  own = after.split(/Alternative|Larger alternative|Better-sourced alternative|Free alternative|Not to use|Or none/).first.to_s
  lic = license_for(own) || (row && license_for(row[:licence])) || (ref_line && license_for(ref_line)) || license_for(body)
  unless lic
    warn!("#{ctx}: no licence found for #{url}")
    lic = ['PD', PD_URL]
  end
  credit = plain(desc).split(" – ").first.to_s
  credit = credit.gsub(/\s*\([^()]*(?:see [A-Z]\d|composers\.yaml|paintings\.yaml|painting of|already|the app|crop|card)[^()]*\)/, "")
  credit = credit.sub(/[\s.:–-]+\z/, "").sub(/\A([a-z])/) { $1.upcase }
  if (explicit = own[/credit(?: line)?[^“.]{0,30}“([^”]+)”/i, 1])
    credit = "#{credit}. #{explicit}" unless credit.include?(explicit)
  elsif !%w[PD CC0].include?(lic[0])
    credit = "#{credit} (#{lic[0]})"
  end
  { 'url' => url, 'credit' => credit, 'license_url' => lic[1] }
end

# ---------- cards ----------

def loc_map(card)
  h = {}
  card[:bullets].each { |b| (l = LOC_LABEL[b[:label]]) && h[l] = locale_lines(b) }
  h
end

def tr_hash(per_loc) = LOCALES.to_h { |l| [l, per_loc[l]] }

def piece_of(card)
  b = card[:bullets].find { |x| x[:label] == 'Piece id' }
  b && b[:text][/`([^`]+)`/, 1]
end

def original_of(card)
  b = card[:bullets].find { |x| x[:label] =~ /\AOriginal\b/ }
  return nil unless b
  t = b[:text].strip
  close = { "„" => "“", "“" => "”", "«" => "»", "”" => "”", "‚" => "‘" }[t[0]]
  # keep only the quotation itself; drop editor notes after it
  if close && (i = t.index(close, 1)) then t = t[0..i] end
  t
end

def card_status(card)
  b = card[:bullets].find { |x| x[:label] == 'Status' }
  b && status_of(b[:text])
end

def sources_items(line)
  s = line.sub(/\A(Sources|Source|Kaynaklar|Kaynak|Quellen|Quelle):\s*/, '').sub(/\.\s*\z/, '')
  s.split(/;\s+/).map(&:strip).reject(&:empty?)
end

def convert_card(card, moment, ctx, table)
  card[:bullets] = bullets(card[:lines])
  loc = loc_map(card)
  kind_raw = card[:kind_raw]
  missing = LOCALES.reject { |l| loc[l]&.any? }
  warn!("#{ctx}: missing locales #{missing.join(',')}") unless missing.empty?
  st = card_status(card)
  out = []
  case kind_raw
  when 'Hook'
    moment[:place] = tr_hash(LOCALES.to_h { |l| [l, loc[l]&.first] })
    c = { 'kind' => 'hook', 'text' => tr_hash(LOCALES.to_h { |l| [l, (loc[l] || [])[1..]&.join(' ')] }) }
    c['status'] = st if st
    out << c
  when 'Narrative'
    c = { 'kind' => 'text', 'text' => tr_hash(LOCALES.to_h { |l| [l, loc[l]&.join("\n")] }) }
    c['status'] = st if st
    if (o = original_of(card)) then c['original'] = o end
    if (img = build_image(card, moment[:raw_cards], table, ctx)) then c['image'] = img end
    out << c
  when 'Quote'
    text = {}; attr = {}
    LOCALES.each do |l|
      a, t = (loc[l] || []).partition { |x| x =~ /\A[–—] / }
      text[l] = t.join("\n")
      attr[l] = a.first&.sub(/\A[–—]\s*/, '')
    end
    c = { 'kind' => 'quote', 'text' => text }
    if (o = original_of(card)) then c['original'] = o end
    c['attribution'] = attr if attr.values.any?
    warn!("#{ctx}: quote without attribution") unless attr.values.all?
    c['status'] = st if st
    if (img = build_image(card, moment[:raw_cards], table, ctx)) then c['image'] = img end
    out << c
  when 'Listen now'
    piece = piece_of(card)
    warn!("#{ctx}: listen without piece id") unless piece
    c = { 'kind' => 'listen', 'piece' => piece,
          'text' => tr_hash(LOCALES.to_h { |l| [l, loc[l]&.join("\n")&.sub(LISTEN_TAIL, '')] }) }
    c['status'] = st if st
    out << c
  when 'Sources'
    out << { 'kind' => 'sources', 'items' => (loc['en'] || []).flat_map { |x| sources_items(x) } }
  when 'The claim'
    # first line is the "Myth or fact?" label; the claim follows
    c = { 'kind' => 'claim', 'text' => tr_hash(LOCALES.to_h { |l| [l, (loc[l] || [])[1..]&.join("\n")] }) }
    c['status'] = st if st
    out << c
  when 'Verdict and why'
    label = {}; text = {}
    LOCALES.each do |l|
      s = (loc[l] || []).join("\n")
      m = s.match(/\A(.+?[.!?])\s+(.*)\z/m)
      label[l] = m ? m[1].sub(/\.\z/, '') : s
      text[l] = m ? m[2] : ''
    end
    en = label['en'].downcase
    verdict = if en.include?('half') then 'half'
              elsif en.include?('nobody knows') || en.include?('unknown') then 'unknown'
              elsif en =~ /myth|legend|not a fact|joke/ then 'myth'
              elsif en.include?('fact') || en.include?('true') then 'fact'
              end
    warn!("#{ctx}: verdict not recognised: #{label['en']}") unless verdict
    c = { 'kind' => 'verdict', 'verdict' => verdict, 'label' => label, 'text' => text }
    c['status'] = st if st
    out << c
  else
    if kind_raw =~ /and sources\z/
      # myths: closing card = text + "Sources: …" + "Listen now ›"
      body = {}; src = []
      LOCALES.each do |l|
        s, t = (loc[l] || []).partition { |x| x =~ /\A(Sources|Kaynaklar|Quellen):/ }
        src = s.map { |x| x.sub(LISTEN_TAIL, '') }.flat_map { |x| sources_items(x) } if l == 'en'
        body[l] = t.join("\n").sub(LISTEN_TAIL, '')
      end
      piece = piece_of(card)
      if piece
        c = { 'kind' => 'listen', 'piece' => piece, 'text' => body }
      else
        warn!("#{ctx}: closing card without piece id")
        c = { 'kind' => 'text', 'text' => body }
      end
      c['status'] = st if st
      out << c
      out << { 'kind' => 'sources', 'items' => src }
    else
      warn!("#{ctx}: unknown card kind '#{kind_raw}', skipped")
    end
  end
  out
end

# Myth items: the composer each one is about (composers.yaml id; nil when the figure, e.g. Paganini,
# is not in composers.yaml). The app shows it on the myth rows and links myths from the composer page.
MYTH_COMPOSERS = {
  'D' => 'beethoven', 'E' => 'allegri', 'F' => 'pachelbel', 'G' => 'vivaldi', 'H' => 'albinoni', 'I' => 'bach',
  'J' => 'mozart', 'K' => 'mozart', 'L' => 'salieri', 'M' => 'mozart', 'N' => 'beethoven', 'O' => 'beethoven',
  'P' => nil, 'Q' => 'chopin', 'R' => 'tchaikovsky', 'S' => 'stravinsky',
  'T' => 'handel', 'U' => 'chopin', 'V' => 'ravel', 'W' => 'liszt'
}.freeze

def convert(file)
  base = File.basename(file, '.md')
  myths = base == 'myths'
  table = image_table(file)
  out_moments = parse_file(file).map do |m|
    hook_id = "#{myths ? 'myth' : base}-#{m[:letter]}"
    hook = HOOKS[hook_id]
    warn!("#{base}: no hooks.json entry #{hook_id}") unless hook
    heading = m[:heading]
    title_en = myths ? heading.sub(/\AMyth or fact\?\s*/, '') : heading.split(' · ').first
    mom = { raw_cards: m[:cards] }
    cards = m[:cards].flat_map { |c| convert_card(c, mom, "#{base} #{c[:id]}", table) }
    t = TITLES[hook_id] || {}
    warn!("#{hook_id}: no TR/DE title in titles.yaml") unless t['tr'] && t['de']
    out = {
      'id' => hook_id.downcase,
      'letter' => m[:letter],
      **(myths ? { 'composer' => MYTH_COMPOSERS.fetch(m[:letter]) { warn!("myths: no composer for #{m[:letter]}"); nil } } : {}),
      'free' => myths ? true : (hook ? hook['free'] == true : false),
      'year' => hook && hook['year'],
      'title' => { 'en' => title_en, 'tr' => t['tr'], 'de' => t['de'] }
    }
    out['place'] = mom[:place] if mom[:place]
    out['hook_image'] = hook_id
    out['cards'] = cards
    out
  end
  out_moments = out_moments.each_with_index.sort_by { |x, i| [x['year'] || 0, i] }.map(&:first)
  doc = myths ? { 'moments' => out_moments } : { 'composer' => base, 'moments' => out_moments }
  header = "# Generated from content/drafts/seruven/#{base}.md by content/seruven/tools/convert.rb.\n" \
           "# Schema: project-knowledge/1.7-coding-plan.md (Serüven YAML schema).\n"
  File.write(File.join(OUT, "#{base}.yaml"), header + YAML.dump(doc, line_width: -1).sub(/\A---\n/, ''))
  out_moments.size
end

files = Dir[File.join(DRAFTS, '*.md')].reject { |f| File.basename(f).start_with?('_') }.sort
files = files.select { |f| ARGV.include?(File.basename(f, '.md')) } unless ARGV.empty?
total = files.sum { |f| convert(f) }
puts "files=#{files.size} moments=#{total} warnings=#{$warnings.size}"
$warnings.each { |w| puts "WARN #{w}" }
