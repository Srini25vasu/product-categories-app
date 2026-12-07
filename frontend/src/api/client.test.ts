import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, request } from './client'

function mockFetch(response: Response) {
  const fetchMock = vi.fn().mockResolvedValue(response)
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

describe('request', () => {
  afterEach(() => vi.unstubAllGlobals())

  it('prefixes the path and parses JSON responses', async () => {
    const fetchMock = mockFetch(Response.json([{ id: 1 }]))

    await expect(request('products')).resolves.toEqual([{ id: 1 }])
    expect(fetchMock).toHaveBeenCalledWith('/api/v1/products', expect.anything())
  })

  it('resolves to undefined for 204 responses', async () => {
    mockFetch(new Response(null, { status: 204 }))

    await expect(request('/v1/products/1', { method: 'DELETE' })).resolves.toBeUndefined()
  })

  it('turns problem details into an ApiError', async () => {
    mockFetch(
      Response.json(
        { status: 400, detail: 'Request validation failed', errors: { name: 'must not be blank' } },
        { status: 400 },
      ),
    )

    const error = await request('/products').catch((e: unknown) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({
      status: 400,
      message: 'Request validation failed',
      fieldErrors: { name: 'must not be blank' },
    })
  })

  it('handles error responses without a body', async () => {
    mockFetch(new Response('gateway down', { status: 502, statusText: 'Bad Gateway' }))

    await expect(request('/products')).rejects.toThrow('Bad Gateway')
  })
})
