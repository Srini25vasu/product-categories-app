/** Parses a numeric id from a route or query parameter; `undefined` if absent or not a number. */
export function parseId(value: string | null | undefined): number | undefined {
  if (!value) return undefined
  const id = Number(value)
  return Number.isInteger(id) ? id : undefined
}
