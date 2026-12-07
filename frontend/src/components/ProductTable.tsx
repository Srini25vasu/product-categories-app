import { Link } from 'react-router'
import type { Product } from '../api/types'
import { formatMoney } from '../lib/format'

interface ProductTableProps {
  products: Product[]
}

export function ProductTable({ products }: ProductTableProps) {
  if (products.length === 0) {
    return <p className="muted">No products in this category yet.</p>
  }

  return (
    <table className="products">
      <thead>
        <tr>
          <th scope="col">Product</th>
          <th scope="col" className="number">
            Price
          </th>
          <th scope="col" className="number">
            Price (EUR)
          </th>
        </tr>
      </thead>
      <tbody>
        {products.map((product) => (
          <tr key={product.id}>
            <td>
              <Link to={`/products/${product.id}`}>{product.name}</Link>
            </td>
            <td className="number">{formatMoney(product.price.amount, product.price.currency)}</td>
            <td className="number">{formatMoney(product.priceEur, 'EUR')}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
