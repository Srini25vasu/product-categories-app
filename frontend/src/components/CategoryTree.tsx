import { useState } from 'react'
import { Link } from 'react-router'
import type { CategoryTreeNode } from '../api/types'
import { findPath } from '../lib/tree'

interface CategoryTreeProps {
  nodes: CategoryTreeNode[]
  selectedId?: number
}

/**
 * Collapsible category tree. The ancestors of the selected category are expanded automatically
 * unless the user collapsed them explicitly.
 */
export function CategoryTree({ nodes, selectedId }: CategoryTreeProps) {
  const [toggled, setToggled] = useState<Map<number, boolean>>(new Map())
  const ancestorIds = new Set(
    selectedId === undefined ? [] : findPath(nodes, selectedId).map((node) => node.id),
  )

  const isExpanded = (id: number) => toggled.get(id) ?? (ancestorIds.has(id) && id !== selectedId)
  const toggle = (id: number) => setToggled((current) => new Map(current).set(id, !isExpanded(id)))

  return (
    <ul className="tree" role="tree" aria-label="Categories">
      {nodes.map((node) => (
        <TreeItem
          key={node.id}
          node={node}
          selectedId={selectedId}
          isExpanded={isExpanded}
          onToggle={toggle}
        />
      ))}
    </ul>
  )
}

interface TreeItemProps {
  node: CategoryTreeNode
  selectedId?: number
  isExpanded: (id: number) => boolean
  onToggle: (id: number) => void
}

function TreeItem({ node, selectedId, isExpanded, onToggle }: TreeItemProps) {
  const hasChildren = node.children.length > 0
  const expanded = hasChildren && isExpanded(node.id)
  const selected = node.id === selectedId

  return (
    <li role="treeitem" aria-expanded={hasChildren ? expanded : undefined} aria-selected={selected}>
      <div className={`tree-row${selected ? ' selected' : ''}`}>
        {hasChildren ? (
          <button
            type="button"
            className="tree-toggle"
            aria-label={`${expanded ? 'Collapse' : 'Expand'} ${node.name}`}
            onClick={() => onToggle(node.id)}
          >
            {expanded ? '▾' : '▸'}
          </button>
        ) : (
          <span className="tree-toggle" aria-hidden />
        )}
        <Link to={`/categories/${node.id}`} aria-current={selected ? 'page' : undefined}>
          {node.name}
        </Link>
      </div>
      {expanded && (
        <ul role="group">
          {node.children.map((child) => (
            <TreeItem
              key={child.id}
              node={child}
              selectedId={selectedId}
              isExpanded={isExpanded}
              onToggle={onToggle}
            />
          ))}
        </ul>
      )}
    </li>
  )
}
