// Small client for the portal pages. Text is always set with textContent, never innerHTML.
function validateAmount(value) {
  const n = Number(value);
  return Number.isFinite(n) && n > 0 && n < 1000000;
}

function showToast(message) {
  const el = document.getElementById("toast");
  if (el) {
    el.textContent = message;
  }
}

function renderAccounts(text) {
  const el = document.getElementById("accounts");
  if (el) {
    el.textContent = text;
  }
}

async function loadAccounts(user) {
  const res = await fetch("/accounts?user=" + encodeURIComponent(user));
  renderAccounts(await res.text());
}

async function submitTransfer(from, to, amount) {
  if (!validateAmount(amount)) {
    showToast("Enter an amount between 0 and 1,000,000");
    return false;
  }
  const body = new URLSearchParams({ from: from, to: to, amount: String(amount) });
  const res = await fetch("/transfer", { method: "POST", body: body });
  showToast(res.ok ? "Transfer sent" : "Transfer was rejected");
  return res.ok;
}

async function refreshAll(user) {
  await loadAccounts(user);
  const res = await fetch("/statements?view=summary");
  showToast(res.ok ? "Updated" : "Could not refresh");
}

function legacyFormatCurrency(n) {
  return "$" + Number(n).toFixed(2);
}
