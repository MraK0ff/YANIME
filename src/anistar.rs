//! Part of YANIME, derived from the existing AniStar Kotlin parser.
//! Original project: https://github.com/Helandy/YummyTV (CC BY-NC 4.0; see NOTICE).
//! Network access, HTML fetching, and player integration remain in platform adapters.

use regex::Regex;
use serde::{Deserialize, Serialize};
use std::sync::OnceLock;
use url::Url;

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct CatalogEntry {
    pub url: String,
    pub title: String,
    pub alternative_title: Option<String>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct AnimePage {
    pub news_id: u64,
    pub title: String,
    pub alternative_title: Option<String>,
    pub year: Option<u16>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct PlaylistEntry {
    pub episode_number: u32,
    pub streams: Vec<QualityStream>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "camelCase")]
pub struct QualityStream {
    pub quality: u16,
    pub url: String,
}

fn regex_cell(cell: &'static OnceLock<Regex>, pattern: &str) -> &'static Regex {
    cell.get_or_init(|| Regex::new(pattern).expect("static regex must be valid"))
}
fn short_block() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r#"(?i)class\s*=\s*["'][^"']*\bshort\b[^"']*["']"#)
}
fn href() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r#"(?i)href\s*=\s*["']([^"']+)["']"#)
}
fn year_pattern() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r"\b(19\d{2}|20\d{2})\b")
}
fn news_id_pattern() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r"(?i)/(\d+)-[^/?#]*\.html(?:[?#]|$)")
}
fn entry_start() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r#"title:\s*"([^"]*)",\s*media_id:"#)
}
fn files_pattern() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r"(?s)(?:^|[^A-Za-z_])files:\s*\[(.*?)]")
}
fn files_as_pattern() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r"(?s)files_as:\s*\[(.*?)]")
}
fn file_pattern() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r#"title:\s*"([0-9]+)",\s*file:\s*"([^"]+)""#)
}
fn number_pattern() -> &'static Regex {
    static R: OnceLock<Regex> = OnceLock::new();
    regex_cell(&R, r"\d+")
}

/// Parse catalog cards with the same boundaries, category filter, title split,
/// supported-host allowlist, and HTTPS-only policy as the Kotlin implementation.
pub fn parse_search_page(html: &str, base_url: &str) -> Vec<CatalogEntry> {
    let mut starts: Vec<usize> = short_block().find_iter(html).map(|m| m.start()).collect();
    if starts.is_empty() {
        let lower = html.to_lowercase();
        let mut cursor = 0;
        while let Some(offset) = lower[cursor..].find("news_header") {
            starts.push(cursor + offset);
            cursor += offset + "news_header".len();
        }
    }
    if starts.is_empty() {
        return Vec::new();
    }

    let mut result = Vec::new();
    for (index, start) in starts.iter().enumerate() {
        let end = starts.get(index + 1).copied().unwrap_or(html.len());
        let block = &html[*start..end];
        let Some(category) = category_block(block) else {
            continue;
        };
        if !is_anime_category(category) {
            continue;
        }

        let header = after_case_insensitive(block, "news_header").unwrap_or(block);
        let Some(link_match) = href().captures(header) else {
            continue;
        };
        let Some(raw_url) = link_match.get(1).map(|m| m.as_str()) else {
            continue;
        };
        let Some(absolute_url) = resolve_supported_url(base_url, raw_url) else {
            continue;
        };
        let Some(first_link) = href().find(header) else {
            continue;
        };
        let after_href = &header[first_link.end()..];
        let Some(tag_end) = after_href.find('>') else {
            continue;
        };
        let anchor_body = &after_href[tag_end + 1..];
        let Some(close) = find_case_insensitive(anchor_body, "</a>") else {
            continue;
        };
        let label = decode_html(&strip_html(&anchor_body[..close]))
            .trim()
            .to_owned();
        if label.is_empty() {
            continue;
        }
        let (title, alternative_title) = split_titles(&label);
        if !result
            .iter()
            .any(|entry: &CatalogEntry| entry.url == absolute_url)
        {
            result.push(CatalogEntry {
                url: absolute_url,
                title,
                alternative_title,
            });
        }
    }
    result
}

/// Parse a detail page. The news identifier is read from the URL path.
pub fn parse_anime_page(html: &str, page_url: &str) -> Option<AnimePage> {
    if !is_anime_category(category_block(html)?) {
        return None;
    }
    let parsed_url = Url::parse(page_url).ok()?;
    let id = news_id_pattern()
        .captures(parsed_url.path())?
        .get(1)?
        .as_str()
        .parse::<u64>()
        .ok()?;
    if id == 0 {
        return None;
    }

    let marker = find_case_insensitive(html, "itemprop=\"name")?;
    let after_marker = &html[marker..];
    let tag_end = after_marker.find('>')?;
    let title_end = find_case_insensitive(&after_marker[tag_end + 1..], "</")?;
    let title_raw = decode_html(&strip_html(
        &after_marker[tag_end + 1..tag_end + 1 + title_end],
    ));
    let title_raw = title_raw.trim();
    if title_raw.is_empty() {
        return None;
    }
    let (title, alternative_title) = split_titles(title_raw);

    let year_text = after_case_insensitive(html, ">Год выпуска:")?
        .split("</li>")
        .next()
        .unwrap_or("");
    let year = year_pattern()
        .captures(year_text)
        .and_then(|capture| capture.get(1))
        .and_then(|value| value.as_str().parse::<u16>().ok());

    Some(AnimePage {
        news_id: id,
        title,
        alternative_title,
        year,
    })
}

/// Parse episode records and prefer HLS streams across files/files_as per quality.
/// Entries without playable URLs are ignored, matching the current Kotlin logic.
pub fn parse_playlist(html: &str) -> Vec<PlaylistEntry> {
    let starts: Vec<_> = entry_start()
        .captures_iter(html)
        .filter_map(|capture| {
            let whole = capture.get(0)?;
            let title = capture.get(1)?.as_str().to_owned();
            Some((whole.start(), title))
        })
        .collect();

    let mut output = Vec::new();
    for (index, (start, title)) in starts.iter().enumerate() {
        let end = starts
            .get(index + 1)
            .map(|entry| entry.0)
            .unwrap_or(html.len());
        let block = &html[*start..end];
        let primary = parse_files(block, files_pattern());
        let secondary = parse_files(block, files_as_pattern());
        let mut qualities: Vec<u16> = primary
            .iter()
            .chain(secondary.iter())
            .map(|(q, _)| *q)
            .collect();
        qualities.sort_unstable();
        qualities.dedup();

        let streams: Vec<QualityStream> = qualities
            .into_iter()
            .filter_map(|quality| {
                let hls = primary
                    .iter()
                    .chain(secondary.iter())
                    .find(|(q, url)| *q == quality && is_hls(url))
                    .map(|(_, url)| url.clone());
                let fallback = primary
                    .iter()
                    .find(|(q, _)| *q == quality)
                    .map(|(_, url)| url.clone());
                hls.or(fallback).map(|url| QualityStream { quality, url })
            })
            .collect();
        if streams.is_empty() {
            continue;
        }

        let episode_number = number_pattern()
            .find(title)
            .and_then(|m| m.as_str().parse::<u32>().ok())
            .filter(|number| *number > 0)
            .unwrap_or(index as u32 + 1);
        output.push(PlaylistEntry {
            episode_number,
            streams,
        });
    }
    output
}

fn parse_files(block: &str, pattern: &Regex) -> Vec<(u16, String)> {
    let Some(capture) = pattern.captures(block) else {
        return Vec::new();
    };
    let Some(body) = capture.get(1) else {
        return Vec::new();
    };
    file_pattern()
        .captures_iter(body.as_str())
        .filter_map(|item| {
            let quality = item.get(1)?.as_str().parse::<u16>().ok()?;
            let url = item.get(2)?.as_str().to_owned();
            Some((quality, url))
        })
        .collect()
}

fn is_hls(value: &str) -> bool {
    value.split('?').next().unwrap_or(value).ends_with(".m3u8")
}

fn category_block(html: &str) -> Option<&str> {
    let start = find_case_insensitive(html, ">Категория:")?;
    let rest = &html[start..];
    let end = find_case_insensitive(rest, "</p>")?;
    Some(&rest[..end])
}

fn is_anime_category(category: &str) -> bool {
    let lower = category.to_lowercase();
    lower.contains(">аниме<") && !lower.contains(">хентай<")
}

fn resolve_supported_url(base: &str, value: &str) -> Option<String> {
    let base = Url::parse(&format!("{}/", base.trim_end_matches('/'))).ok()?;
    let resolved = base.join(value.trim()).ok()?;
    if resolved.scheme() != "https" {
        return None;
    }
    let host = resolved.host_str()?.to_ascii_lowercase();
    let allowed = ["anistar.org", "astar.pw", "astar.bz"];
    if !allowed
        .iter()
        .any(|domain| host == *domain || host.ends_with(&format!(".{domain}")))
    {
        return None;
    }
    Some(resolved.to_string())
}

fn split_titles(value: &str) -> (String, Option<String>) {
    let mut parts = value.splitn(2, " / ");
    let title = parts.next().unwrap_or("").trim().to_owned();
    let alternative = parts
        .next()
        .map(str::trim)
        .filter(|s| !s.is_empty())
        .map(str::to_owned);
    (title, alternative)
}

fn strip_html(value: &str) -> String {
    static TAGS: OnceLock<Regex> = OnceLock::new();
    let without_tags = TAGS
        .get_or_init(|| Regex::new(r"<[^>]*>").unwrap())
        .replace_all(value, " ");
    static SPACES: OnceLock<Regex> = OnceLock::new();
    SPACES
        .get_or_init(|| Regex::new(r"\s+").unwrap())
        .replace_all(&without_tags, " ")
        .into_owned()
}

fn decode_html(value: &str) -> String {
    value
        .replace("&nbsp;", " ")
        .replace("&NBSP;", " ")
        .replace("&amp;", "&")
        .replace("&AMP;", "&")
        .replace("&quot;", "\"")
        .replace("&QUOT;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
}

fn find_case_insensitive(haystack: &str, needle: &str) -> Option<usize> {
    haystack.to_lowercase().find(&needle.to_lowercase())
}

fn after_case_insensitive<'a>(haystack: &'a str, needle: &str) -> Option<&'a str> {
    let start = find_case_insensitive(haystack, needle)?;
    haystack.get(start + needle.len()..)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn playlist_prefers_hls_and_falls_back_to_primary_stream() {
        let html = r#"
            title: "Серия 391", media_id: 1,
            files: [{title: "360", file: "https://cdn.test/360.mp4/index.m3u8"},
                    {title: "720", file: "https://cdn.test/token/720.mp4"}],
            files_as: [{title: "720", file: "https://cdn.test/720/index.m3u8"}]
        "#;
        let parsed = parse_playlist(html);
        assert_eq!(parsed.len(), 1);
        assert_eq!(parsed[0].episode_number, 391);
        assert_eq!(parsed[0].streams.len(), 2);
        assert_eq!(parsed[0].streams[1].url, "https://cdn.test/720/index.m3u8");
    }

    #[test]
    fn parses_the_real_project_playlist_fixture_without_mp4_fallbacks() {
        let fixture =
            include_str!("../source/anistar/data/src/test/resources/anistar-playlist.html");
        let entries = parse_playlist(fixture);
        assert_eq!(
            entries
                .iter()
                .take(3)
                .map(|entry| entry.episode_number)
                .collect::<Vec<_>>(),
            vec![391, 392, 393]
        );
        assert_eq!(entries.len(), 4);
        assert_eq!(entries[3].episode_number, 4);
        assert!(
            entries
                .iter()
                .flat_map(|entry| entry.streams.iter())
                .all(|stream| {
                    stream.url.ends_with("/index.m3u8") || stream.url.contains("/media=hls5/")
                })
        );
    }

    #[test]
    fn playlist_numbers_specials_by_order() {
        let html = r#"title: "Специальный выпуск", media_id: 1,
            files: [{title: "480", file: "https://cdn.test/special.m3u8"}]"#;
        assert_eq!(parse_playlist(html)[0].episode_number, 1);
    }

    #[test]
    fn catalog_filters_hentai_and_splits_alternative_title() {
        let html = r#"<div class="short"><p>Категория: <a>Аниме</a></p>
            <div class="news_header"><a href="/123-test.html">Название / Alternative</a></div></div>
            <div class="short"><p>Категория: <a>Хентай</a></p>
            <div class="news_header"><a href="/124-test.html">Nope</a></div></div>"#;
        let parsed = parse_search_page(html, "https://anistar.org");
        assert_eq!(parsed.len(), 1);
        assert_eq!(parsed[0].title, "Название");
        assert_eq!(parsed[0].alternative_title.as_deref(), Some("Alternative"));
    }

    #[test]
    fn catalog_supports_astar_mirrors_and_news_header_fallback() {
        let html = r#"<div id="dle-content">
            <div class="news_header"><a href="/7558-dvoryanstvo-noblesse.html">Noblesse / Дворянство</a></div>
            <p>Категория: <a>Аниме</a></p>
            <div class="news_header"><a href="/7559-site-news.html">Site news</a></div>
            <p>Категория: <a>Новости сайта</a></p>
        </div>"#;
        let parsed = parse_search_page(html, "https://v1.astar.pw");
        assert_eq!(parsed.len(), 1);
        assert_eq!(
            parsed[0].url,
            "https://v1.astar.pw/7558-dvoryanstvo-noblesse.html"
        );
        assert_eq!(parsed[0].title, "Noblesse");
        assert_eq!(parsed[0].alternative_title.as_deref(), Some("Дворянство"));
    }

    #[test]
    fn catalog_rejects_untrusted_hosts() {
        let html = r#"<div class="short"><p>Категория: <a>Аниме</a></p>
            <div class="news_header"><a href="https://evil.example/123-test.html">X</a></div></div>"#;
        assert!(parse_search_page(html, "https://anistar.org").is_empty());
    }

    #[test]
    fn detail_page_extracts_id_title_and_year() {
        let html = r#"<p>Категория: <a>Аниме</a></p><h1 itemprop="name">Тайтл / Title</h1>
            <li>Год выпуска: 2024</li>"#;
        let page = parse_anime_page(html, "https://anistar.org/987-title.html").unwrap();
        assert_eq!(page.news_id, 987);
        assert_eq!(page.title, "Тайтл");
        assert_eq!(page.alternative_title.as_deref(), Some("Title"));
        assert_eq!(page.year, Some(2024));
    }
}
