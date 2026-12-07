// Mirrors the DTOs of the backend API (see /v3/api-docs).

export interface Category {
  id: number
  name: string
  parentId: number | null
}

export interface CategoryTreeNode {
  id: number
  name: string
  children: CategoryTreeNode[]
}

export interface CategoryRequest {
  name: string
  parentId: number | null
}

export interface Money {
  amount: number
  currency: string
}

export interface Product {
  id: number
  name: string
  description: string | null
  categoryId: number
  price: Money
  priceEur: number
  exchangeRate: number
  exchangeRateDate: string
}

export interface ProductRequest {
  name: string
  description: string | null
  categoryId: number
  price: Money
}

export interface Currency {
  code: string
  name: string
}

/** RFC 9457 problem details as returned by the backend for every error. */
export interface ProblemDetail {
  status: number
  title?: string
  detail?: string
  errors?: Record<string, string>
}
