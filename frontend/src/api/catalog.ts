import { jsonBody, request } from './client'
import type {
  Category,
  CategoryRequest,
  CategoryTreeNode,
  Currency,
  Product,
  ProductRequest,
} from './types'

export const categoryApi = {
  tree: () => request<CategoryTreeNode[]>('categories/tree'),
  get: (id: number) => request<Category>(`categories/${id}`),
  path: (id: number) => request<Category[]>(`categories/${id}/path`),
  create: (category: CategoryRequest) =>
    request<Category>('categories', { method: 'POST', body: jsonBody(category) }),
  update: (id: number, category: CategoryRequest) =>
    request<Category>(`categories/${id}`, { method: 'PUT', body: jsonBody(category) }),
  delete: (id: number) => request<void>(`categories/${id}`, { method: 'DELETE' }),
  search: (searchStr: string | undefined, page: number | undefined, size: number | undefined) => request<Category>(`categories/search?searchStr=${searchStr}&page=${page}&size=${size}`, { method: 'GET' })
}

export const productApi = {
  list: (categoryId?: number) =>
    request<Product[]>(
      categoryId === undefined ? 'products' : `products?categoryId=${categoryId}`,
    ),
  get: (id: number) => request<Product>(`products/${id}`),
  create: (product: ProductRequest) =>
    request<Product>('products', { method: 'POST', body: jsonBody(product) }),
  update: (id: number, product: ProductRequest) =>
    request<Product>(`products/${id}`, { method: 'PUT', body: jsonBody(product) }),
  delete: (id: number) => request<void>(`products/${id}`, { method: 'DELETE' }),
}

export const currencyApi = {
  list: () => request<Currency[]>('currencies'),
}
