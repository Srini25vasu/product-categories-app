import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import type { CategoryTreeNode } from '../api/types'
import { CategoryTree } from './CategoryTree'

const tree: CategoryTreeNode[] = [
  {
    id: 1,
    name: 'Electronics',
    children: [{ id: 2, name: 'Computers', children: [{ id: 3, name: 'Laptops', children: [] }] }],
  },
  { id: 4, name: 'Books', children: [] },
]

function renderTree(selectedId?: number) {
  render(
    <MemoryRouter>
      <CategoryTree nodes={tree} selectedId={selectedId} />
    </MemoryRouter>,
  )
}

describe('CategoryTree', () => {
  it('shows only root categories when nothing is selected', () => {
    renderTree()

    expect(screen.getByRole('link', { name: 'Electronics' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Books' })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Computers' })).not.toBeInTheDocument()
  })

  it('expands the ancestors of the selected category and marks it as current', () => {
    renderTree(3)

    const laptops = screen.getByRole('link', { name: 'Laptops' })
    expect(laptops).toHaveAttribute('aria-current', 'page')
    expect(laptops).toHaveAttribute('href', '/categories/3')
  })

  it('expands and collapses categories on toggle', async () => {
    const user = userEvent.setup()
    renderTree()

    await user.click(screen.getByRole('button', { name: 'Expand Electronics' }))
    expect(screen.getByRole('link', { name: 'Computers' })).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Collapse Electronics' }))
    expect(screen.queryByRole('link', { name: 'Computers' })).not.toBeInTheDocument()
  })
})
