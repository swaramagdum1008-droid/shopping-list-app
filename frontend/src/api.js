// Every call to the backend is here, so the rest of the app never uses fetch() directly.

async function request(path, method = 'GET', body) {
  const response = await fetch(`/api${path}`, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.error || 'Something went wrong. Please try again.');
  }
  return data;
}

export const api = {
  getList: () => request('/list'),
  addItem: (item) => request('/items', 'POST', item),
  setPurchased: (id, purchased) => request(`/items/${id}/purchased`, 'PATCH', { purchased }),
  removeItem: (id) => request(`/items/${id}`, 'DELETE'),
  reorder: (ids) => request('/items/order', 'PUT', { ids }),
  setLimit: (limit) => request('/limit', 'PUT', { limit }),
  share: (to) => request('/share', 'POST', { to }),
};

export const money = (value) =>
  new Intl.NumberFormat('en-GB', { style: 'currency', currency: 'GBP' }).format(value ?? 0);
