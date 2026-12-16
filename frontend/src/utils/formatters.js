const inrFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  maximumFractionDigits: 2,
});

export function formatINR(amount) {
  const numeric = Number(amount);
  if (Number.isNaN(numeric)) {
    return '₹0.00';
  }
  return inrFormatter.format(numeric);
}
