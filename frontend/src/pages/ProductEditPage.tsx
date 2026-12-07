import { useNavigate, useParams, useSearchParams } from 'react-router'
import { useCategoryTree, useCurrencies, useProduct, useSaveProduct } from '../api/queries'
import type { ProductRequest } from '../api/types'
import { ErrorMessage } from '../components/ErrorMessage'
import { ProductForm } from '../components/ProductForm'
import { parseId } from '../lib/ids'

/** Creates a product (`/products/new`) or edits an existing one (`/products/:productId/edit`). */
export function ProductEditPage() {
  const navigate = useNavigate()
  const productId = parseId(useParams().productId)
  const defaultCategoryId = parseId(useSearchParams()[0].get('categoryId'))
  const isNew = productId === undefined

  const product = useProduct(productId)
  const tree = useCategoryTree()
  const currencies = useCurrencies()
  const saveProduct = useSaveProduct()

  if (product.error || tree.error) return <ErrorMessage error={product.error ?? tree.error} />
  if (!tree.data || (!isNew && !product.data)) return null

  const handleSubmit = (request: ProductRequest) =>
    saveProduct.mutate(
      { id: productId, product: request },
      { onSuccess: (saved) => navigate(`/products/${saved.id}`) },
    )

  return (
    <>
      <h1>{isNew ? 'New product' : `Edit ${product.data?.name}`}</h1>
      {currencies.error && (
        <p className="hint">
          Currencies could not be loaded; only EUR prices can be entered right now.
        </p>
      )}
      <ProductForm
        key={productId ?? 'new'}
        tree={tree.data}
        currencies={currencies.data ?? []}
        product={product.data}
        defaultCategoryId={defaultCategoryId}
        submitting={saveProduct.isPending}
        error={saveProduct.error}
        onSubmit={handleSubmit}
        onCancel={() => navigate(-1)}
      />
    </>
  )
}
