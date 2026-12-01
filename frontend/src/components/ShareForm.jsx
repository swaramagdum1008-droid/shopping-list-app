import { useState } from 'react';
import { api } from '../api.js';

// Story 9: email the list
export default function ShareForm() {
  const [to, setTo] = useState('');
  const [message, setMessage] = useState(null); // { text, isError }
  const [sending, setSending] = useState(false);

  const submit = async (event) => {
    event.preventDefault();
    setSending(true);
    setMessage(null);
    try {
      const result = await api.share(to);
      setMessage({ text: result.message, isError: false });
      setTo('');
    } catch (e) {
      setMessage({ text: e.message, isError: true });
    } finally {
      setSending(false);
    }
  };

  return (
    <form className="card" onSubmit={submit}>
      <h2>Share by email</h2>
      <div className="row">
        <input type="email" placeholder="partner@example.com" value={to}
               onChange={(e) => setTo(e.target.value)} required aria-label="Email address" />
        <button type="submit" disabled={sending}>{sending ? 'Sending...' : 'Send'}</button>
      </div>
      {message && <p className={message.isError ? 'error' : 'success'} role="status">{message.text}</p>}
    </form>
  );
}
