// Thin wrapper around fetch for the Spring Boot REST API.

const AUTH_KEY = 'bmf-admin-auth';

export class ApiError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors ?? {};
  }
}

export const adminAuth = {
  get: () => sessionStorage.getItem(AUTH_KEY),
  set: (username, password) => sessionStorage.setItem(AUTH_KEY, btoa(`${username}:${password}`)),
  clear: () => sessionStorage.removeItem(AUTH_KEY),
};

async function request(method, path, { body, admin = false } = {}) {
  // X-Requested-With stops Spring Security from triggering the browser's native login popup on 401
  const headers = { 'X-Requested-With': 'XMLHttpRequest' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (admin && adminAuth.get()) headers.Authorization = `Basic ${adminAuth.get()}`;

  let response;
  try {
    response = await fetch(path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Please try again.');
  }

  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const message =
      response.status === 401
        ? 'Invalid username or password.'
        : data?.detail || 'Something went wrong. Please try again.';
    throw new ApiError(response.status, message, data?.errors);
  }
  return data;
}

export const api = {
  getActiveDeals: () => request('GET', '/api/deals'),
  createBooking: (booking) => request('POST', '/api/bookings', { body: booking }),

  admin: {
    getDeals: () => request('GET', '/api/admin/deals', { admin: true }),
    createDeal: (deal) => request('POST', '/api/admin/deals', { body: deal, admin: true }),
    updateDeal: (id, deal) => request('PUT', `/api/admin/deals/${id}`, { body: deal, admin: true }),
    deleteDeal: (id) => request('DELETE', `/api/admin/deals/${id}`, { admin: true }),
    getBookings: () => request('GET', '/api/admin/bookings', { admin: true }),
  },
};
