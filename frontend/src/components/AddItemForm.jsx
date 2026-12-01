import { useState } from 'react';

// Story 2: add an item
export default function AddItemForm({ onAdd }) {
  const [name, setName] = useState('');
  const [price, setPrice] = useState('');
  const [quantity, setQuantity] = useState(1);
  const [error, setError] = useState('');

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    const added = await onAdd(
        {
          name: name.trim(),
          price: price === '' ? 0 : Number(price),
          quantity: Number(quantity),
        },
        setError, // an error from the back end is shown inside this form
    );
    if (added) {
      setName('');
      setPrice('');
      setQuantity(1);
    }
  };

  return (
      <form className="card" onSubmit={submit}>
        <div className="row">
          <input placeholder="Item (e.g. Apples)" value={name} maxLength={100}
                 onChange={(e) => { setName(e.target.value); setError(''); }}
                 required aria-label="Item name" />
          <input type="number" placeholder="Price £" value={price} min="0" step="0.01"
                 onChange={(e) => setPrice(e.target.value)} aria-label="Price" className="small" />
          <input type="number" value={quantity} min="1" max="999"
                 onChange={(e) => setQuantity(e.target.value)} aria-label="Quantity" className="tiny" />
          <button type="submit">Add</button>
        </div>
        {error && <p className="error" role="alert">{error}</p>}
      </form>
  );
}