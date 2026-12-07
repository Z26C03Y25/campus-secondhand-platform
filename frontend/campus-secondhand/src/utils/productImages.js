export function parseProductImages(value) {
  if (typeof value !== 'string') return []

  // Keep the comma between a data URL's media type and its Base64 bytes.
  return value.trim().split(/(?<!;base64),\s*(?=data:image\/|https?:\/\/|\/|\.\.?\/)/i)
    .map(image => image.trim())
    .filter(Boolean)
}
