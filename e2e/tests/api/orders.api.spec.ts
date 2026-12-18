import { test, expect } from '@playwright/test';

// Replace the text 202210867 (inside the quotes) with your own student number.
const studentId = '202210867';

test.describe('POST /api/orders', () => {
  test(`202210867 - valid request returns 201 with id, status and total`, async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: 2, unitPrice: 30 },
    });

    expect(response.status()).toBe(201);
    const body = await response.json();
    expect(typeof body.id).toBe('string');
    expect(body.id.length).toBeGreaterThan(0);
    expect(body.status).toBe('PAID');
    expect(body.total).toBeCloseTo(60, 2);
  });

  // [quantity, unitPrice, expected total]
  const totals: Array<[number, number, number]> = [
    [2, 30, 60],        // no discount
    [4, 25, 100],       // subtotal exactly 100 -> NO discount
    [1, 100.01, 90.009], // just above 100 -> 10% discount
    [5, 30, 135],       // clearly above 100 -> 10% discount
  ];

  for (const [quantity, unitPrice, expected] of totals) {
    test(`returned total matches the rule for ${quantity} x ${unitPrice}`, async ({ request }) => {
      const response = await request.post('/api/orders', {
        data: { customerId: studentId, quantity, unitPrice },
      });

      expect(response.status()).toBe(201);
      const body = await response.json();
      expect(body.total).toBeCloseTo(expected, 2);
    });
  }

  test('empty customer id returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: '', quantity: 2, unitPrice: 30 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Customer id is required');
  });

  test('quantity of zero returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: 0, unitPrice: 30 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Quantity');
  });

  test('negative quantity returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: -3, unitPrice: 30 },
    });

    expect(response.status()).toBe(400);
  });

  test('unit price of zero returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: 1, unitPrice: 0 },
    });

    expect(response.status()).toBe(400);
    expect(await response.text()).toContain('Unit price');
  });
});

test.describe('GET /api/orders/{id}', () => {
  test('unknown order id returns 404', async ({ request }) => {
    const response = await request.get('/api/orders/does-not-exist');

    expect(response.status()).toBe(404);
  });

  test('a created order can be read back', async ({ request }) => {
    const created = await request.post('/api/orders', {
      data: { customerId: studentId, quantity: 3, unitPrice: 10 },
    });
    expect(created.status()).toBe(201);
    const createdBody = await created.json();

    const response = await request.get(`/api/orders/${createdBody.id}`);

    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.id).toBe(createdBody.id);
    expect(body.customerId).toBe(studentId);
    expect(body.quantity).toBe(3);
    expect(body.unitPrice).toBeCloseTo(10, 2);
    expect(body.total).toBeCloseTo(30, 2);
    expect(body.status).toBe('PAID');
  });
});
