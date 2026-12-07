import type { CategoryTreeNode } from '../api/types'
import { flattenTree } from '../lib/tree'

interface CategorySelectProps {
  id: string
  tree: CategoryTreeNode[]
  value: number | null
  onChange: (id: number | null) => void
  /** Label of an extra "no category" option; omit to make a category mandatory. */
  emptyLabel?: string
  /** Categories that cannot be chosen. */
  disabledIds?: Set<number>
  required?: boolean
}

/** A `<select>` listing the category tree with indentation. */
export function CategorySelect({
  id,
  tree,
  value,
  onChange,
  emptyLabel,
  disabledIds,
  required,
}: CategorySelectProps) {
  return (
    <select
      id={id}
      value={value ?? ''}
      required={required}
      onChange={(event) => onChange(event.target.value === '' ? null : Number(event.target.value))}
    >
      <option value="" disabled={emptyLabel === undefined}>
        {emptyLabel ?? 'Select a category…'}
      </option>
      {flattenTree(tree).map((category) => (
        <option key={category.id} value={category.id} disabled={disabledIds?.has(category.id)}>
          {'  '.repeat(category.depth) + category.name}
        </option>
      ))}
    </select>
  )
}
