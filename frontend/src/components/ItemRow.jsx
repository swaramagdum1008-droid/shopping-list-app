import { money } from '../api.js';

// Stories 3, 4 and 6: remove, tick off, reorder
export default function ItemRow({ item, isFirst, isLast, onToggle, onRemove, onMoveUp, onMoveDown }) {
  return (
    <li className={item.purchased ? 'item done' : 'item'}>
      <label>
        <input type="checkbox" checked={item.purchased} onChange={onToggle} />
        <span className="name">{item.name}</span>
        <span className="muted"> × {item.quantity}</span>
      </label>
      <span className="price">{money(item.price * item.quantity)}</span>
      <span className="actions">
        <button className="icon" onClick={onMoveUp} disabled={isFirst} aria-label={`Move ${item.name} up`}>↑</button>
        <button className="icon" onClick={onMoveDown} disabled={isLast} aria-label={`Move ${item.name} down`}>↓</button>
        <button className="icon danger" onClick={onRemove} aria-label={`Remove ${item.name}`}>✕</button>
      </span>
    </li>
  );
}
