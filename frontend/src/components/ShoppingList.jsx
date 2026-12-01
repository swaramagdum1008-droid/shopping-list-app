import { useEffect, useState } from 'react';
import { api } from '../api.js';
import AddItemForm from './AddItemForm.jsx';
import ItemRow from './ItemRow.jsx';
import BudgetPanel from './BudgetPanel.jsx';
import ShareForm from './ShareForm.jsx';

export default function ShoppingList() {
  const [list, setList] = useState(null); // { items, total, spendingLimit, overBudget }
  const [error, setError] = useState('');

  // Runs an API call that returns the updated list and saves it in state.
  // Returns true if it worked, so a form knows when to clear itself.
  const update = async (apiCall, onError = setError) => {
    setError('');
    try {
      setList(await apiCall());
      return true;
    } catch (e) {
      onError(e.message);
      return false;
    }
  };

  // Story 5: the list is saved in the database, so we just load it when the page opens.
  useEffect(() => { update(api.getList); }, []);

  // Story 6: swap an item with the one above (-1) or below (+1).
  const move = (index, direction) => {
    const ids = list.items.map((item) => item.id);
    const target = index + direction;
    [ids[index], ids[target]] = [ids[target], ids[index]];
    update(() => api.reorder(ids));
  };

  if (!list) return <p>{error || 'Loading...'}</p>;

  const remaining = list.items.filter((item) => !item.purchased).length;

  // Event handlers passed to child components.
  const handleSetLimit = (limit) => {
    update(() => api.setLimit(limit));
  };

  // Returns the result so the form only clears its inputs on success.
  const handleAddItem = (item, onError) => {
    return update(() => api.addItem(item), onError);
  };

  const handleToggle = (item) => {
    update(() => api.setPurchased(item.id, !item.purchased));
  };

  const handleRemove = (id) => {
    update(() => api.removeItem(id));
  };

  return (
    <>
      {error && <p className="error" role="alert">{error}</p>}

      <BudgetPanel list={list} onSetLimit={handleSetLimit} />

      <AddItemForm onAdd={handleAddItem} />

      <section className="card">
        <h2>Items {list.items.length > 0 && <small>({remaining} still to find)</small>}</h2>
        {list.items.length === 0 && <p className="muted">Your list is empty. Add something above.</p>}
        <ul className="items">
          {list.items.map((item, index) => (
            <ItemRow
              key={item.id}
              item={item}
              isFirst={index === 0}
              isLast={index === list.items.length - 1}
              onToggle={() => handleToggle(item)}
              onRemove={() => handleRemove(item.id)}
              onMoveUp={() => move(index, -1)}
              onMoveDown={() => move(index, 1)}
            />
          ))}
        </ul>
      </section>

      <ShareForm />
    </>
  );
}
