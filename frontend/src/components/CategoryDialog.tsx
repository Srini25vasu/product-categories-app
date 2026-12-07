import { useState, type FormEvent } from 'react'
import { useCategoryTree, useSaveCategory } from '../api/queries'
import type { Category } from '../api/types'
import { subtreeIds } from '../lib/tree'
import { CategorySelect } from './CategorySelect'
import { ErrorMessage } from './ErrorMessage'

interface CategoryDialogProps {
  /** The category to edit; omit to create a new one. */
  category?: Category
  /** Preselected parent for a new category. */
  parentId?: number | null
  onClose: (saved?: Category) => void
}

export function CategoryDialog({ category, parentId = null, onClose }: CategoryDialogProps) {
  const { data: tree = [] } = useCategoryTree()
  const saveCategory = useSaveCategory()
  const [name, setName] = useState(category?.name ?? '')
  const [parent, setParent] = useState<number | null>(category ? category.parentId : parentId)

  // A category cannot be moved below itself or one of its descendants.
  const disabledIds = category ? subtreeIds(tree, category.id) : undefined

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault()
    saveCategory.mutate(
      { id: category?.id, category: { name, parentId: parent } },
      { onSuccess: (saved) => onClose(saved) },
    )
  }

  return (
    <div className="dialog-backdrop">
      <form
        className="dialog"
        role="dialog"
        aria-modal="true"
        aria-labelledby="category-dialog-title"
        onSubmit={handleSubmit}
      >
        <h2 id="category-dialog-title">{category ? 'Edit category' : 'New category'}</h2>
        <label htmlFor="category-name">Name</label>
        <input
          id="category-name"
          value={name}
          required
          maxLength={100}
          autoFocus
          onChange={(event) => setName(event.target.value)}
        />
        <label htmlFor="category-parent">Parent category</label>
        <CategorySelect
          id="category-parent"
          tree={tree}
          value={parent}
          onChange={setParent}
          emptyLabel="— None (top level) —"
          disabledIds={disabledIds}
        />
        <ErrorMessage error={saveCategory.error} />
        <div className="actions">
          <button type="button" className="secondary" onClick={() => onClose()}>
            Cancel
          </button>
          <button type="submit" disabled={saveCategory.isPending}>
            Save
          </button>
        </div>
      </form>
    </div>
  )
}
