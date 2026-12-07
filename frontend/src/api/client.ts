import type { ProblemDetail } from './types'

/** An error response from the API, carrying the problem details sent by the backend. */
export class ApiError extends Error {
  readonly status: number
  readonly fieldErrors: Record<string, string>

  constructor(problem: ProblemDetail) {
    super(problem.detail ?? problem.title ?? `Request failed with status ${problem.status}`)
    this.name = 'ApiError'
    this.status = problem.status
    this.fieldErrors = problem.errors ?? {}
  }
}

/** Performs a JSON request against the API. Resolves to `undefined` for empty (204) responses. */
export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const response = await fetch(`/api/v1/${path}`, {
    ...init,
    headers: { Accept: 'application/json', 'Content-Type': 'application/json', ...init.headers },
  })

  if (!response.ok) {
    throw new ApiError(await readProblem(response))
  }
  if (response.status === 204) {
    return undefined as T
  }
  return (await response.json()) as T
}

async function readProblem(response: Response): Promise<ProblemDetail> {
  try {
    return { status: response.status, ...((await response.json()) as Partial<ProblemDetail>) }
  } catch {
    return { status: response.status, title: response.statusText }
  }
}

export const jsonBody = (body: unknown): RequestInit['body'] => JSON.stringify(body)
