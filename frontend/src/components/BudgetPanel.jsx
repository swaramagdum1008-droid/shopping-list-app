import { useState } from 'react';
import { money } from '../api.js';

// Stories 7 and 8: total + spending limit
export default function BudgetPanel({ list, onSetLimit }) {
  const [limit, setLimit] = useState(list.spendingLimit ?? '');

  const submit = (event) => {
    event.preventDefault();
    onSetLimit(limit === '' ? null : Number(limit));
  };

  return (
    <section className={list.overBudget ? 'card over' : 'card'}>
      <div className="total">
        Total: <strong>{money(list.total)}</strong>
        {list.spendingLimit != null && <span className="muted"> of {money(list.spendingLimit)}</span>}
      </div>

      {list.overBudget && (
          <p className="error" role="alert">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true"
                   style={{ verticalAlign: 'text-bottom', marginRight: 6 }}>
                  <path d="M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z" />
              </svg>
              Over budget by {money(list.total - list.spendingLimit)}!
          </p>
      )}

      <form className="row" onSubmit={submit}>
        <input type="number" min="0" step="0.01" placeholder="Spending limit £" value={limit}
               onChange={(e) => setLimit(e.target.value)} aria-label="Spending limit" />
        <button type="submit">Set limit</button>
      </form>
    </section>
  );
}
