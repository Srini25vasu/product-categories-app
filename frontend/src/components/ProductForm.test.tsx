import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../api/client'
import type { CategoryTreeNode, Currency } from '../api/types'
import { ProductForm } from './ProductForm'

const tree: CategoryTreeNode[] = [
  { id: 1, name: 'Electronics', children: [{ id: 2, name: 'Laptops', children: [] }] },
]
const currencies: Currency[] = [
  { code: 'EUR', name: 'Euro' },
  { code: 'USD', name: 'United States Dollar' },
]

function renderForm(props: Partial<Parameters<typeof ProductForm>[0]> = {}) {
  const onSubmit = vi.fn()
  render(
    <ProductForm
      tree={tree}
      currencies={currencies}
      submitting={false}
      error={null}
      onSubmit={onSubmit}
      onCancel={vi.fn()}
      {...props}
    />,
  )
  return onSubmit
}

describe('ProductForm', () => {
  it('submits the entered product', async () => {
    const user = userEvent.setup()
    const onSubmit = renderForm({ defaultCategoryId: 2 })

    await user.type(screen.getByLabelText('Name'), 'MacBook Air')
    await user.type(screen.getByLabelText('Amount'), '1299.99')
    await user.selectOptions(screen.getByLabelText('Currency'), 'USD')
    await user.click(screen.getByRole('button', { name: 'Save' }))

    expect(onSubmit).toHaveBeenCalledWith({
      name: 'MacBook Air',
      description: null,
      categoryId: 2,
      price: { amount: 1299.99, currency: 'USD' },
    })
  })

  it('explains that foreign prices are converted', async () => {
    const user = userEvent.setup()
    renderForm()

    expect(screen.queryByText(/converted to EUR/i)).not.toBeInTheDocument()
    await user.selectOptions(screen.getByLabelText('Currency'), 'USD')
    expect(screen.getByText(/converted to EUR/i)).toBeInTheDocument()
  })

  it('shows field errors returned by the API', () => {
    renderForm({
      error: new ApiError({
        status: 400,
        detail: 'Request validation failed',
        errors: { name: 'must not be blank' },
      }),
    })

    expect(screen.getByText('must not be blank')).toBeInTheDocument()
    expect(screen.getByRole('alert')).toHaveTextContent('Request validation failed')
  })
})
