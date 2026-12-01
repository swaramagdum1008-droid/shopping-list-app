import {render, screen} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import App from './App.jsx';
import {api} from './api.js';

jest.mock('./api.js', () => ({
    ...jest.requireActual('./api.js'), api: {
        getList: jest.fn(),
        addItem: jest.fn(),
        removeItem: jest.fn(),
        setPurchased: jest.fn(),
        reorder: jest.fn(),
        setLimit: jest.fn(),
        share: jest.fn(),
    },

}));

test('displays an empty shopping list', async () => {
    api.getList.mockResolvedValue({
        items: [], total: 0, spendingLimit: null, overBudget: false,
    });

    render(<App/>);

    expect(await screen.findByText('Your list is empty. Add something above.')).toBeInTheDocument();
});

test('displays existing groceries', async () => {
    api.getList.mockResolvedValue({
        items: [{
            id: 1, name: 'Milk', price: 2.51, quantity: 1, purchased: false, position: 0,
        },], total: 2.51, spendingLimit: null, overBudget: false,
    });

    render(<App/>);

    expect(await screen.findByText('Milk')).toBeInTheDocument();
});

test('adds a grocery to the shopping list', async () => {
    api.getList.mockResolvedValue({
        items: [], total: 0, spendingLimit: null, overBudget: false,
    });

    api.addItem.mockResolvedValue({
        items: [{
            id: 1, name: 'Milk', price: 2.51, quantity: 1, purchased: false, position: 0,
        },], total: 2.51, spendingLimit: null, overBudget: false,
    });

    const user = userEvent.setup();

    render(<App/>);

    const nameInput = await screen.findByLabelText('Item name');

    await user.type(nameInput, 'Milk');
    await user.type(screen.getByLabelText('Price'), '2.51');
    await user.click(screen.getByRole('button', {name: 'Add'}));

    expect(api.addItem).toHaveBeenCalledWith({
        name: 'Milk', price: 2.51, quantity: 1,
    });

    expect(await screen.findByText('Milk')).toBeInTheDocument();
    expect(nameInput).toHaveValue('');
});

test('displays an error when adding a duplicate grocery', async () => {
    api.getList.mockResolvedValue({
        items: [{
            id: 1, name: 'Milk', price: 2.51, quantity: 1, purchased: false, position: 0,
        },], total: 2.51, spendingLimit: null, overBudget: false,
    });

    api.addItem.mockRejectedValue(new Error('"Milk" is already on your list'));

    const user = userEvent.setup();

    render(<App/>);

    const nameInput = await screen.findByLabelText('Item name');

    await user.type(nameInput, 'Milk');
    await user.click(screen.getByRole('button', {name: 'Add'}));

    expect(await screen.findByRole('alert'))
        .toHaveTextContent('"Milk" is already on your list');

    expect(nameInput).toHaveValue('Milk');
    expect(screen.getAllByText('Milk')).toHaveLength(1);
});

test('removes a grocery from the shopping list', async () => {
    api.getList.mockResolvedValue({
        items: [{
            id: 1, name: 'Milk', price: 2.51, quantity: 1, purchased: false, position: 0,
        },], total: 2.51, spendingLimit: null, overBudget: false,
    });

    api.removeItem.mockResolvedValue({
        items: [], total: 0, spendingLimit: null, overBudget: false,
    });

    const user = userEvent.setup();

    render(<App/>);

    const removeButton = await screen.findByRole('button', {
        name: 'Remove Milk',
    });

    await user.click(removeButton);

    expect(api.removeItem).toHaveBeenCalledWith(1);

    expect(await screen.findByText('Your list is empty. Add something above.')).toBeInTheDocument();

    expect(screen.queryByText('Milk')).not.toBeInTheDocument();
});

test('marks a grocery as purchased and unmarks it', async () => {
    const milk = {
        id: 1, name: 'Milk', price: 2.51, quantity: 1, purchased: false, position: 0,
    };

    const list = {
        items: [milk], total: 2.51, spendingLimit: null, overBudget: false,
    };

    api.getList.mockResolvedValue(list);

    api.setPurchased
        .mockResolvedValueOnce({
            ...list, items: [{...milk, purchased: true}],
        })
        .mockResolvedValueOnce(list);

    const user = userEvent.setup();

    render(<App/>);

    const checkbox = await screen.findByRole('checkbox');

    expect(checkbox).not.toBeChecked();

    await user.click(checkbox);

    expect(api.setPurchased).toHaveBeenCalledWith(1, true);
    expect(checkbox).toBeChecked();

    await user.click(checkbox);

    expect(api.setPurchased).toHaveBeenCalledWith(1, false);
    expect(checkbox).not.toBeChecked();
});

test('reorders groceries in the shopping list', async () => {
    const milk = {
        id: 1, name: 'Milk', price: 2.51, quantity: 1, purchased: false, position: 0,
    };

    const bread = {
        id: 2, name: 'Bread', price: 1.50, quantity: 1, purchased: false, position: 1,
    };

    const list = {
        items: [milk, bread], total: 4.01, spendingLimit: null, overBudget: false,
    };

    api.getList.mockResolvedValue(list);

    api.reorder.mockResolvedValue({
        ...list, items: [{...bread, position: 0}, {...milk, position: 1},],
    });

    const user = userEvent.setup();

    render(<App/>);

    await screen.findByText('Milk');

    expect(screen.getByRole('button', {
        name: 'Move Milk up',
    })).toBeDisabled();

    expect(screen.getByRole('button', {
        name: 'Move Bread down',
    })).toBeDisabled();

    await user.click(screen.getByRole('button', {
        name: 'Move Bread up',
    }));

    expect(api.reorder).toHaveBeenCalledWith([2, 1]);

    const rows = screen.getAllByRole('listitem');

    expect(rows[0]).toHaveTextContent('Bread');
    expect(rows[1]).toHaveTextContent('Milk');
});

test('displays the total price of groceries', async () => {
    api.getList.mockResolvedValue({
        items: [{
            id: 1, name: 'Milk', price: 2.51, quantity: 2, purchased: false, position: 0,
        }, {
            id: 2, name: 'Bread', price: 1.50, quantity: 1, purchased: false, position: 1,
        },], total: 6.52, spendingLimit: null, overBudget: false,
    });

    render(<App/>);

    expect(await screen.findByText('£6.52')).toBeInTheDocument();
});

test('displays a warning when the spending limit is exceeded', async () => {
    const list = {
        items: [{
            id: 1, name: 'Milk', price: 2.51, quantity: 2, purchased: false, position: 0,
        },], total: 5.02, spendingLimit: null, overBudget: false,
    };

    api.getList.mockResolvedValue(list);

    api.setLimit.mockResolvedValue({
        ...list, spendingLimit: 4, overBudget: true,
    });

    const user = userEvent.setup();

    render(<App/>);

    const limitInput = await screen.findByLabelText('Spending limit');

    await user.type(limitInput, '4');
    await user.click(screen.getByRole('button', {name: 'Set limit'}));

    expect(api.setLimit).toHaveBeenCalledWith(4);

    expect(await screen.findByRole('alert'))
        .toHaveTextContent('Over budget by £1.02!');
});

test('successfully shares the shopping list by email', async () => {
    api.getList.mockResolvedValue({
        items: [], total: 0, spendingLimit: null, overBudget: false,
    });

    api.share.mockResolvedValue({
        message: 'Shopping list sent to partner@example.com',
    });

    const user = userEvent.setup();

    render(<App/>);

    const emailInput = await screen.findByLabelText('Email address');

    await user.type(emailInput, 'partner@example.com');

    await user.click(screen.getByRole('button', {name: 'Send'}));

    expect(api.share).toHaveBeenCalledWith('partner@example.com');

    expect(await screen.findByRole('status'))
        .toHaveTextContent('Shopping list sent to partner@example.com');

    expect(emailInput).toHaveValue('');
});

test('displays an error when email sharing fails', async () => {
    api.getList.mockResolvedValue({
        items: [], total: 0, spendingLimit: null, overBudget: false,
    });

    api.share.mockRejectedValue(new Error('Failed to send email'));

    const user = userEvent.setup();

    render(<App/>);

    const emailInput = await screen.findByLabelText('Email address');

    await user.type(emailInput, 'partner@example.com');

    await user.click(screen.getByRole('button', {name: 'Send'}));

    expect(await screen.findByRole('status'))
        .toHaveTextContent('Failed to send email');

    expect(emailInput).toHaveValue('partner@example.com');

    expect(screen.getByRole('button', {name: 'Send'}))
        .toBeEnabled();
});