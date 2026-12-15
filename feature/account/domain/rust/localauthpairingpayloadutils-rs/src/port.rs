//! The Rust port of `LocalAuthPairingPayloadUtils.kt`.
//!
//! Replace each `unimplemented!` with the port of the source function. Return `Err` where
//! the source throws or raises: the caller gets an error there too. After changing a
//! signature, run `rust-anything refresh` to regenerate the bindings. `rust-anything diff` checks
//! behavior against what the source recorded.

#![forbid(unsafe_code)]

const PREFIX: &str = "yanime://pair?";

/// Java `URLEncoder.encode(s, "UTF-8")`: bytes of the UTF-8 form, `+` for space,
/// `%XX` uppercase for the rest; `[a-zA-Z0-9.*-_]` stay literal.
fn java_url_encode(s: &str) -> String {
    let mut out = String::with_capacity(s.len());
    for &b in s.as_bytes() {
        match b {
            b'a'..=b'z' | b'A'..=b'Z' | b'0'..=b'9' | b'.' | b'-' | b'*' | b'_' => {
                out.push(b as char)
            }
            b' ' => out.push('+'),
            _ => out.push_str(&format!("%{b:02X}")),
        }
    }
    out
}

/// Port of `encodeLocalAuthPairingPayload` (`LocalAuthPairingPayloadUtils.kt:15`).
pub fn encode_local_auth_pairing_payload(
    device_id: String,
    code: String,
) -> Result<String, String> {
    Ok(format!(
        "{PREFIX}d={}&c={}",
        java_url_encode(&device_id),
        java_url_encode(&code)
    ))
}
