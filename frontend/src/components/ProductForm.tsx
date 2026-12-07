import { useState, type FormEvent } from 'react'
import { ApiError } from '../api/client'
import type { CategoryTreeNode, Currency, Product, ProductRequest } from '../api/types'
import { CategorySelect } from './CategorySelect'
import { ErrorMessage } from './ErrorMessage'

interface ProductFormProps {
  tree: CategoryTreeNode[]
  currencies: Currency[]
  /** The product to edit; omit to create a new one. */
  product?: Product
  defaultCategoryId?: number
  submitting: boolean
  error: unknown
  onSubmit: (product: ProductRequest) => void
  onCancel: () => void
}

export function ProductForm({
  tree,
  currencies,
  product,
  defaultCategoryId,
  submitting,
  error,
  onSubmit,
  onCancel,
}: ProductFormProps) {
  const [name, setName] = useState(product?.name ?? '')
  const [description, setDescription] = useState(product?.description ?? '')
  const [categoryId, setCategoryId] = useState<number | null>(
    product?.categoryId ?? defaultCategoryId ?? null,
  )
  const [amount, setAmount] = useState(product ? String(product.price.amount) : '')
  const [currency, setCurrency] = useState(product?.price.currency ?? 'EUR')

  const fieldErrors = error instanceof ApiError ? error.fieldErrors : {}

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault()
    if (categoryId === null) return
    onSubmit({
      name,
      description: description.trim() === '' ? null : description,
      categoryId,
      price: { amount: Number(amount), currency },
    })
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <label htmlFor="product-name">Name</label>
      <input
        id="product-name"
        value={name}
        required
        maxLength={200}
        onChange={(event) => setName(event.target.value)}
      />
      <FieldError message={fieldErrors.name} />

      <label htmlFor="product-description">Description</label>
      <textarea
        id="product-description"
        value={description}
        maxLength={2000}
        rows={4}
        onChange={(event) => setDescription(event.target.value)}
      />

      <label htmlFor="product-category">Category</label>
      <CategorySelect
        id="product-category"
        tree={tree}
        value={categoryId}
        onChange={setCategoryId}
        required
      />

      <fieldset className="price">
        <legend>Price</legend>
        <label htmlFor="product-amount">Amount</label>
        <input
          id="product-amount"
          type="number"
          inputMode="decimal"
          min="0"
          step="0.01"
          value={amount}
          required
          onChange={(event) => setAmount(event.target.value)}
        />
        <label htmlFor="product-currency">Currency</label>
        <select
          id="product-currency"
          value={currency}
          onChange={(event) => setCurrency(event.target.value)}
        >
          {currencyOptions(currencies, currency).map(({ code, name }) => (
            <option key={code} value={code}>
              {code} – {name}
            </option>
          ))}
        </select>
        <FieldError message={fieldErrors['price.amount'] ?? fieldErrors['price.currency']} />
        {currency !== 'EUR' && (
          <p className="hint">Converted to EUR with the latest exchange rate when saved.</p>
        )}
      </fieldset>

      <ErrorMessage error={error} />
      <div className="actions">
        <button type="button" className="secondary" onClick={onCancel}>
          Cancel
        </button>
        <button type="submit" disabled={submitting}>
          {submitting ? 'Saving…' : 'Save'}
        </button>
      </div>
    </form>
  )
}

function FieldError({ message }: { message?: string }) {
  return message ? <p className="field-error">{message}</p> : null
}

/** Keeps the selected currency selectable even if the currency list is unavailable. */
function currencyOptions(currencies: Currency[], selected: string): Currency[] {
  return currencies.some((currency) => currency.code === selected)
    ? currencies
    : [{ code: selected, name: selected === 'EUR' ? 'Euro' : selected }, ...currencies]
}
