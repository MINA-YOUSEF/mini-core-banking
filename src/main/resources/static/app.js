const byId = id => document.getElementById(id);
let currentAccountId = null;

async function api(path, body) {
    const options = body
        ? { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) }
        : {};
    const response = await fetch('/api' + path, options);
    const data = await response.json().catch(() => null);
    if (!response.ok) {
        throw new Error(data?.detail || `Request failed (${response.status})`);
    }
    return data;
}

function showMessage(text, isError = false) {
    byId('message').textContent = text;
    byId('message').className = isError ? 'error' : '';
}

// textContent (never innerHTML) keeps user input from being run as HTML.
function element(tag, text) {
    const node = document.createElement(tag);
    node.textContent = text;
    return node;
}

function onSubmit(formId, handler) {
    byId(formId).addEventListener('submit', async event => {
        event.preventDefault();
        const values = Object.fromEntries(new FormData(event.target));
        try {
            showMessage('');
            await handler(values, event.submitter, event.target);
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

async function loadCustomers() {
    const customers = await api('/customers');
    byId('customers').replaceChildren(...customers.map(customer => {
        const item = element('li', `#${customer.customerId} ${customer.fullName} (${customer.email}) `);
        const show = element('button', 'Accounts');
        show.onclick = () => loadAccounts(customer.customerId).catch(e => showMessage(e.message, true));
        item.append(show);
        return item;
    }));
}

async function loadAccounts(customerId) {
    const accounts = await api(`/customers/${customerId}/accounts`);
    const rows = accounts.map(a => element('p',
        `Account ID ${a.accountId}: ${a.accountNumber}, balance ${a.balance.toFixed(2)}, ${a.status}`));
    const open = element('button', `Open account for customer #${customerId}`);
    open.onclick = async () => {
        try {
            await api(`/customers/${customerId}/accounts`, {});
            await loadAccounts(customerId);
        } catch (error) {
            showMessage(error.message, true);
        }
    };
    byId('accounts').replaceChildren(...rows, open);
}

async function showAccount(id) {
    const account = await api(`/accounts/${id}`);
    const history = await api(`/accounts/${id}/transactions`);
    currentAccountId = account.accountId;
    byId('details').textContent =
        `${account.accountNumber} | balance ${account.balance.toFixed(2)} | ${account.status}`;
    byId('export').href = `/api/accounts/${id}/transactions/export`;
    byId('export').hidden = false;
    byId('history').replaceChildren(...history.map(t => {
        const row = document.createElement('tr');
        [t.transactionId, t.transactionType, t.fromAccountId ?? '-', t.toAccountId ?? '-',
            t.amount.toFixed(2), new Date(t.createdAt).toLocaleString(), t.description ?? '']
            .forEach(value => row.append(element('td', value)));
        return row;
    }));
}

onSubmit('customer-form', async (values, button, form) => {
    await api('/customers', values);
    form.reset();
    showMessage('Customer created');
    await loadCustomers();
});

onSubmit('account-form', values => showAccount(values.accountId));

onSubmit('money-form', async ({ accountId, amount, description }, button, form) => {
    await api(`/accounts/${accountId}/${button.value}`, { amount, description });
    form.reset();
    showMessage('Done');
    await showAccount(accountId);
});

onSubmit('transfer-form', async (values, button, form) => {
    await api('/transfers', values);
    form.reset();
    showMessage('Transfer completed');
    await showAccount(currentAccountId ?? values.fromAccountId);
});

loadCustomers().catch(error => showMessage(error.message, true));
