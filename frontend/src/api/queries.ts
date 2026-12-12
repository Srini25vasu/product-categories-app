import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { categoryApi, currencyApi, productApi } from './catalog'
import type { CategoryRequest, ProductRequest } from './types'

const keys = {
  categories: ['categories'] as const,
  categoryTree: ['categories', 'tree'] as const,
  category: (id: number) => ['categories', id] as const,
  categoryPath: (id: number) => ['categories', id, 'path'] as const,
  products: ['products'] as const,
  productList: (categoryId?: number) => ['products', 'list', categoryId ?? 'all'] as const,
  product: (id: number) => ['products', id] as const,
  currencies: ['currencies'] as const,
  search:(searchStr?: string, page?: number, size?: number) => ['search', searchStr ?? "", page ?? "", size ?? ""] as const
}

export const useCategoryTree = () =>
  useQuery({ queryKey: keys.categoryTree, queryFn: categoryApi.tree })

export const useCategory = (id: number) =>
  useQuery({ queryKey: keys.category(id), queryFn: () => categoryApi.get(id) })

export const useCategoryPath = (id: number | undefined) =>
  useQuery({
    queryKey: keys.categoryPath(id ?? -1),
    queryFn: () => categoryApi.path(id!),
    enabled: id !== undefined,
  })

export const useCategorySearch = (searchStr: string | undefined, page: number | undefined, size: number | undefined) => 
  useQuery({
    queryKey: keys.search(searchStr, page, size),
    queryFn: () => categoryApi.search(searchStr, page, size)    
  })

export const useProducts = (categoryId?: number) =>
  useQuery({ queryKey: keys.productList(categoryId), queryFn: () => productApi.list(categoryId) })

export const useProduct = (id: number | undefined) =>
  useQuery({
    queryKey: keys.product(id ?? -1),
    queryFn: () => productApi.get(id!),
    enabled: id !== undefined,
  })

export const useCurrencies = () =>
  useQuery({ queryKey: keys.currencies, queryFn: currencyApi.list, staleTime: Infinity })

/** Category changes can affect any category or product listing, so both are refreshed. */
function useInvalidateCatalog() {
  const queryClient = useQueryClient()
  return () =>
    Promise.all([
      queryClient.invalidateQueries({ queryKey: keys.categories }),
      queryClient.invalidateQueries({ queryKey: keys.products }),
    ])
}

export function useSaveCategory() {
  const invalidate = useInvalidateCatalog()
  return useMutation({
    mutationFn: ({ id, category }: { id?: number; category: CategoryRequest }) =>
      id === undefined ? categoryApi.create(category) : categoryApi.update(id, category),
    onSuccess: invalidate,
  })
}

export function useDeleteCategory() {
  const invalidate = useInvalidateCatalog()
  return useMutation({ mutationFn: categoryApi.delete, onSuccess: invalidate })
}

export function useSaveProduct() {
  const invalidate = useInvalidateCatalog()
  return useMutation({
    mutationFn: ({ id, product }: { id?: number; product: ProductRequest }) =>
      id === undefined ? productApi.create(product) : productApi.update(id, product),
    onSuccess: invalidate,
  })
}

export function useDeleteProduct() {
  const invalidate = useInvalidateCatalog()
  return useMutation({ mutationFn: productApi.delete, onSuccess: invalidate })
}
