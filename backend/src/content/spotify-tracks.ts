import { readFileSync } from "node:fs";

/** Spotify track(s) of every movement: backend/data/spotify-tracks.json, written by content/research/spotify-tracks.py. */
export type SpotifyTracks = { album: string; tracks: Record<string, string[]>; split?: Record<string, number> };

let loaded: Record<string, SpotifyTracks> | undefined;
export function spotifyTracks(): Record<string, SpotifyTracks> {
  return (loaded ??= JSON.parse(readFileSync(new URL("../../data/spotify-tracks.json", import.meta.url), "utf8")));
}
