import type { CategoryTreeNode } from '../api/types'

/** Returns the nodes from a root down to the node with `id`, or an empty array if it is not in the tree. */
export function findPath(nodes: CategoryTreeNode[], id: number): CategoryTreeNode[] {
  for (const node of nodes) {
    if (node.id === id) return [node]
    const below = findPath(node.children, id)
    if (below.length > 0) return [node, ...below]
  }
  return []
}

export interface FlatCategory {
  id: number
  name: string
  depth: number
}

/** Flattens the tree depth-first, e.g. to render it as indented `<option>`s. */
export function flattenTree(nodes: CategoryTreeNode[], depth = 0): FlatCategory[] {
  return nodes.flatMap((node) => [
    { id: node.id, name: node.name, depth },
    ...flattenTree(node.children, depth + 1),
  ])
}

/** Ids of the node with `id` and all its descendants. */
export function subtreeIds(nodes: CategoryTreeNode[], id: number): Set<number> {
  const node = findPath(nodes, id).at(-1)
  return new Set(node ? flattenTree([node]).map((category) => category.id) : [])
}
