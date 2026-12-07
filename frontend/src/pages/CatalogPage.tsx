import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { useCategory, useDeleteCategory, useProducts } from '../api/queries'
import type { Category } from '../api/types'
import { CategoryBreadcrumb } from '../components/CategoryBreadcrumb'
import { CategoryDialog } from '../components/CategoryDialog'
import { ErrorMessage } from '../components/ErrorMessage'
import { ProductTable } from '../components/ProductTable'
import { parseId } from '../lib/ids'

/** Lists all products, or those of one category including its subcategories. */
export function CatalogPage() {
  const categoryId = parseId(useParams().categoryId)
  const products = useProducts(categoryId)

  return (
    <>
      <CategoryBreadcrumb categoryId={categoryId} />
      {categoryId === undefined ? (
        <div className="page-header">
          <h1>All products</h1>
          <Link className="button" to="/products/new">
            New product
          </Link>
        </div>
      ) : (
        <CategoryHeader key={categoryId} categoryId={categoryId} />
      )}
      <ErrorMessage error={products.error} />
      {products.data && <ProductTable products={products.data} />}
    </>
  )
}

type DialogState = { mode: 'edit' } | { mode: 'add-child' } | null

function CategoryHeader({ categoryId }: { categoryId: number }) {
  const navigate = useNavigate()
  const { data: category, error } = useCategory(categoryId)
  const deleteCategory = useDeleteCategory()
  const [dialog, setDialog] = useState<DialogState>(null)

  if (error) return <ErrorMessage error={error} />
  if (!category) return null

  const handleDelete = () => {
    if (!window.confirm(`Delete the category "${category.name}"?`)) return
    deleteCategory.mutate(category.id, {
      onSuccess: () =>
        navigate(category.parentId === null ? '/' : `/categories/${category.parentId}`),
    })
  }

  const closeDialog = (saved?: Category) => {
    setDialog(null)
    if (saved && saved.id !== category.id) navigate(`/categories/${saved.id}`)
  }

  return (
    <>
      <div className="page-header">
        <h1>{category.name}</h1>
        <div className="actions">
          <button type="button" className="secondary" onClick={() => setDialog({ mode: 'edit' })}>
            Edit
          </button>
          <button
            type="button"
            className="secondary"
            onClick={() => setDialog({ mode: 'add-child' })}
          >
            Add subcategory
          </button>
          <button type="button" className="danger" onClick={handleDelete}>
            Delete
          </button>
          <Link className="button" to={`/products/new?categoryId=${category.id}`}>
            New product
          </Link>
        </div>
      </div>
      <ErrorMessage error={deleteCategory.error} />
      {dialog?.mode === 'edit' && <CategoryDialog category={category} onClose={closeDialog} />}
      {dialog?.mode === 'add-child' && (
        <CategoryDialog parentId={category.id} onClose={closeDialog} />
      )}
    </>
  )
}
