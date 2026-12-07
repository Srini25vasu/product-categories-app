import { describe, expect, it } from 'vitest'
import type { CategoryTreeNode } from '../api/types'
import { findPath, flattenTree, subtreeIds } from './tree'

const tree: CategoryTreeNode[] = [
  {
    id: 1,
    name: 'Electronics',
    children: [
      { id: 2, name: 'Computers', children: [{ id: 3, name: 'Laptops', children: [] }] },
      { id: 4, name: 'Phones', children: [] },
    ],
  },
  { id: 5, name: 'Books', children: [] },
]

describe('findPath', () => {
  it('returns the nodes from the root down to the node', () => {
    expect(findPath(tree, 3).map((node) => node.name)).toEqual([
      'Electronics',
      'Computers',
      'Laptops',
    ])
  })

  it('returns an empty path for unknown ids', () => {
    expect(findPath(tree, 99)).toEqual([])
  })
})

describe('flattenTree', () => {
  it('lists nodes depth-first with their depth', () => {
    expect(flattenTree(tree).map(({ name, depth }) => `${depth}:${name}`)).toEqual([
      '0:Electronics',
      '1:Computers',
      '2:Laptops',
      '1:Phones',
      '0:Books',
    ])
  })
})

describe('subtreeIds', () => {
  it('contains the node and all its descendants', () => {
    expect(subtreeIds(tree, 1)).toEqual(new Set([1, 2, 3, 4]))
    expect(subtreeIds(tree, 5)).toEqual(new Set([5]))
  })
})
