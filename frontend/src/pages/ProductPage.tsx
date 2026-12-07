import { Link, useNavigate, useParams } from 'react-router'
import { useDeleteProduct, useProduct } from '../api/queries'
import { CategoryBreadcrumb } from '../components/CategoryBreadcrumb'
import { ErrorMessage } from '../components/ErrorMessage'
import { formatDate, formatMoney } from '../lib/format'
import { parseId } from '../lib/ids'

export function ProductPage() {
  const navigate = useNavigate()
  const productId = parseId(useParams().productId)
  const { data: product, error } = useProduct(productId)
  const deleteProduct = useDeleteProduct()

  if (error) return <ErrorMessage error={error} />
  if (!product) return null

  const isEuro = product.price.currency === 'EUR'

  const handleDelete = () => {
    if (!window.confirm(`Delete "${product.name}"?`)) return
    deleteProduct.mutate(product.id, {
      onSuccess: () => navigate(`/categories/${product.categoryId}`),
    })
  }

  return (
    <article>
      <CategoryBreadcrumb categoryId={product.categoryId} current={product.name} />
      <div className="page-header">
        <h1>{product.name}</h1>
        <div className="actions">
          <Link className="button secondary" to={`/products/${product.id}/edit`}>
            Edit
          </Link>
          <button type="button" className="danger" onClick={handleDelete}>
            Delete
          </button>
        </div>
      </div>
      <ErrorMessage error={deleteProduct.error} />

      {product.description && <p className="description">{product.description}</p>}

      <dl className="details">
        <dt>Price</dt>
        <dd className="price-eur">{formatMoney(product.priceEur, 'EUR')}</dd>
        {!isEuro && (
          <>
            <dt>Original price</dt>
            <dd>{formatMoney(product.price.amount, product.price.currency)}</dd>
            <dt>Exchange rate</dt>
            <dd>
              1 EUR = {product.exchangeRate} {product.price.currency}
              <span className="muted"> (as of {formatDate(product.exchangeRateDate)})</span>
            </dd>
          </>
        )}
      </dl>
    </article>
  )
}
