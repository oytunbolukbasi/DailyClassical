# Validates content/seruven/*.yaml against the Serüven schema
# (project-knowledge/1.7-coding-plan.md, "Serüven YAML schema").
#
# Usage: ruby content/seruven/tools/validate.rb [content/seruven/*.yaml]
Encoding.default_external = Encoding::UTF_8
require 'yaml'
require 'json'

ROOT = File.expand_path('../../..', __dir__)
LANGS = %w[en tr de].freeze
HOOK_IDS = JSON.parse(File.read(File.join(ROOT, 'design/quiz-seruven/hooks/hooks.json'))).map { |h| h['id'] }.to_h { |i| [i, true] }
PIECES = Dir[File.join(ROOT, 'content/en/pieces/*.md')].to_h { |f| [File.basename(f, '.md'), true] }
COMPOSERS = (YAML.load_file(File.join(ROOT, 'content/composers.yaml')) || []).map { |c| c['id'] }.to_h { |i| [i, true] }

MOMENT_KEYS = %w[id letter composer free year title place hook_image cards].freeze
CARD_KEYS = {
  'hook' => %w[kind text status],
  'text' => %w[kind text status image original],
  'quote' => %w[kind text original attribution status image],
  'archive' => %w[kind text status image],
  'listen' => %w[kind piece text status],
  'sources' => %w[kind items],
  'claim' => %w[kind text status],
  'verdict' => %w[kind verdict label text status]
}.freeze
REQUIRED = {
  'hook' => %w[text], 'text' => %w[text], 'quote' => %w[text], 'archive' => %w[image],
  'listen' => %w[piece text], 'sources' => %w[items], 'claim' => %w[text], 'verdict' => %w[verdict label text]
}.freeze
VERDICTS = %w[myth fact half unknown].freeze
STATUSES = %w[D P L].freeze

files = ARGV.empty? ? Dir[File.join(ROOT, 'content/seruven/*.yaml')].sort : ARGV
errs = 0
n_moments = 0
n_cards = 0
moment_ids = {}

files.each do |f|
  base = File.basename(f, '.yaml')
  myths = base == 'myths'
  err = ->(m) { puts "#{base}: #{m}"; errs += 1 }
  begin
    d = YAML.load_file(f)
  rescue => e
    err.("PARSE #{e.message[0, 160]}"); next
  end
  unless d.is_a?(Hash) && d['moments'].is_a?(Array) && !d['moments'].empty?
    err.('no moments'); next
  end
  extra = d.keys - (myths ? %w[moments] : %w[composer moments])
  err.("stray top-level keys #{extra.inspect}") unless extra.empty?
  unless myths
    err.("composer '#{d['composer']}' != file name") unless d['composer'] == base
    err.("composer '#{base}' not in content/composers.yaml") unless COMPOSERS[base]
  end
  prefix = myths ? 'myth' : base
  free = 0
  d['moments'].each_with_index do |m, mi|
    n_moments += 1
    mid = m['id'] || "##{mi}"
    e = ->(msg) { err.("#{mid}: #{msg}") }
    stray = m.keys - MOMENT_KEYS
    e.("stray keys #{stray.inspect}") unless stray.empty?
    e.('letter must be one capital letter') unless m['letter'].to_s =~ /\A[A-Z]\z/
    e.("id must be #{prefix}-#{m['letter'].to_s.downcase}") unless m['id'] == "#{prefix}-#{m['letter'].to_s.downcase}"
    e.('duplicate moment id') if moment_ids[m['id']]
    moment_ids[m['id']] = true
    e.('free must be true/false') unless [true, false].include?(m['free'])
    free += 1 if m['free'] == true
    e.('myths must all be free') if myths && m['free'] != true
    e.('year must be an integer') unless m['year'].is_a?(Integer)
    loc = ->(v, what) { e.("#{what}: needs non-empty #{LANGS.join('/')}") unless v.is_a?(Hash) && LANGS.all? { |l| v[l].is_a?(String) && !v[l].strip.empty? } && (v.keys - LANGS).empty? }
    loc.(m['title'], 'title')
    if myths
      loc.(m['place'], 'place') if m.key?('place')
    else
      loc.(m['place'], 'place')
    end
    hi = m['hook_image']
    e.("hook_image '#{hi}' must be #{prefix}-#{m['letter']}") unless hi == "#{prefix}-#{m['letter']}"
    e.("hook_image '#{hi}' not in hooks.json") unless HOOK_IDS[hi]
    cards = m['cards']
    unless cards.is_a?(Array) && !cards.empty?
      e.('no cards'); next
    end
    kinds = cards.map { |c| c.is_a?(Hash) ? c['kind'] : nil }
    if myths
      e.("first card must be claim, got #{kinds.first}") unless kinds.first == 'claim'
      e.("second card must be verdict, got #{kinds[1]}") unless kinds[1] == 'verdict'
    else
      e.("first card must be hook, got #{kinds.first}") unless kinds.first == 'hook'
      e.('hook appears more than once') if kinds.count('hook') > 1
      e.('claim/verdict cards only belong in myths.yaml') if kinds.include?('claim') || kinds.include?('verdict')
    end
    e.("last card must be sources, got #{kinds.last}") unless kinds.last == 'sources'
    e.('needs exactly one listen card') unless kinds.count('listen') == 1
    e.('listen must come right before sources') unless kinds[-2] == 'listen'
    cards.each_with_index do |c, ci|
      n_cards += 1
      ce = ->(msg) { e.("card #{ci} (#{c.is_a?(Hash) ? c['kind'] : '?'}): #{msg}") }
      unless c.is_a?(Hash) && CARD_KEYS[c['kind']]
        ce.("unknown kind #{c.inspect[0, 60]}"); next
      end
      stray = c.keys - CARD_KEYS[c['kind']]
      ce.("stray keys #{stray.inspect}") unless stray.empty?
      REQUIRED[c['kind']].each { |k| ce.("missing #{k}") if c[k].nil? }
      %w[text label attribution].each { |k| loc.(c[k], "card #{ci} #{k}") if c.key?(k) && !(c['kind'] == 'sources') }
      ce.("status must be D/P/L, got #{c['status'].inspect}") if c.key?('status') && !STATUSES.include?(c['status'])
      ce.('original must be a non-empty string') if c.key?('original') && !(c['original'].is_a?(String) && !c['original'].strip.empty?)
      if (img = c['image'])
        ok = img.is_a?(Hash) && (img.keys - %w[url credit license_url]).empty? &&
             img['url'].to_s.start_with?('https://commons.wikimedia.org/wiki/File:') &&
             !img['credit'].to_s.strip.empty? && img['license_url'].to_s.start_with?('https://creativecommons.org/')
        ce.("bad image #{img.inspect[0, 120]}") unless ok
      end
      case c['kind']
      when 'listen'
        ce.("piece '#{c['piece']}' not in content/en/pieces/") unless PIECES[c['piece']]
      when 'sources'
        ok = c['items'].is_a?(Array) && !c['items'].empty? && c['items'].all? { |x| x.is_a?(String) && !x.strip.empty? }
        ce.('items must be a non-empty list of strings') unless ok
      when 'verdict'
        ce.("verdict must be one of #{VERDICTS.join('/')}") unless VERDICTS.include?(c['verdict'])
      end
    end
  end
  err.("needs exactly one free moment, has #{free}") if !myths && free != 1
end

puts "files=#{files.size} moments=#{n_moments} cards=#{n_cards} errors=#{errs}"
exit(errs.zero? ? 0 : 1)
