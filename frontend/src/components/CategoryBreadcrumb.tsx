import { Link } from 'react-router'
import { useCategoryPath } from '../api/queries'

interface CategoryBreadcrumbProps {
  categoryId?: number
  /** Rendered as the last, non-link element (e.g. the product name). */
  current?: string
}

/** Shows the full category path, as resolved by the backend, from the root down to `categoryId`. */
export function CategoryBreadcrumb({ categoryId, current }: CategoryBreadcrumbProps) {
  const { data: path = [] } = useCategoryPath(categoryId)

  return (
    <nav aria-label="Breadcrumb">
      <ol className="breadcrumb">
        <li>
          <Link to="/">All products</Link>
        </li>
        {path.map((category) => (
          <li key={category.id}>
            <Link to={`/categories/${category.id}`}>{category.name}</Link>
          </li>
        ))}
        {current && <li aria-current="page">{current}</li>}
      </ol>
    </nav>
  )
}
