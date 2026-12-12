import { useState } from 'react'
import { Link, Outlet, Route, Routes, useMatch, useNavigate } from 'react-router'
import { useCategoryTree, useProduct } from './api/queries'
import { CategoryDialog } from './components/CategoryDialog'
import { CategoryTree } from './components/CategoryTree'
import { ErrorMessage } from './components/ErrorMessage'
import { parseId } from './lib/ids'
import { CatalogPage } from './pages/CatalogPage'
import { ProductEditPage } from './pages/ProductEditPage'
import { ProductPage } from './pages/ProductPage'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<CatalogPage />} />
        <Route path="categories/:categoryId" element={<CatalogPage />} />
        <Route path="products/new" element={<ProductEditPage />} />
        <Route path="products/:productId" element={<ProductPage />} />
        <Route path="products/:productId/edit" element={<ProductEditPage />} />
        <Route path="*" element={<p>Page not found.</p>} />
      </Route>
    </Routes>
  )
}

function Layout() {
  return (
    <div className="layout">
      <header className="app-header">
        <Link to="/">Product Catalog</Link>
      </header>
      <aside className="sidebar">
        <Sidebar />
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}

function Sidebar() {
  const navigate = useNavigate()
  const tree = useCategoryTree()
  const selectedId = useSelectedCategoryId()
  const [creating, setCreating] = useState(false)

  return (
    <>
      <div className="sidebar-header">
        <h2>Categories</h2>
        <input placeholder='search' className='search'></input>
        <button type="button" className="secondary small" onClick={() => setCreating(true)}>
          + New
        </button>
      </div>
      <ErrorMessage error={tree.error} />
      {tree.data && <CategoryTree nodes={tree.data} selectedId={selectedId} />}
      {creating && (
        <CategoryDialog
          onClose={(saved) => {
            setCreating(false)
            if (saved) navigate(`/categories/${saved.id}`)
          }}
        />
      )}
    </>
  )
}

/** The category to highlight in the tree: the viewed category, or the category of the viewed product. */
function useSelectedCategoryId(): number | undefined {
  const categoryMatch = useMatch('/categories/:categoryId')
  const productMatch = useMatch('/products/:productId/*')
  const { data: product } = useProduct(parseId(productMatch?.params.productId))
  return parseId(categoryMatch?.params.categoryId) ?? product?.categoryId
}
