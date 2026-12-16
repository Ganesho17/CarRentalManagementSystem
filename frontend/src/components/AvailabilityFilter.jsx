const FILTER_OPTIONS = [
  { key: 'ALL', label: 'All' },
  { key: 'AVAILABLE', label: 'Available' },
  { key: 'UNAVAILABLE', label: 'Unavailable' },
];

export default function AvailabilityFilter({ value, onChange, counts }) {
  return (
    <div
      className="inline-flex rounded-xl border border-slate-200 bg-white p-1 shadow-sm"
      role="group"
      aria-label="Filter cars by availability"
    >
      {FILTER_OPTIONS.map((option) => {
        const isActive = value === option.key;
        const count = counts?.[option.key] ?? 0;

        return (
          <button
            key={option.key}
            type="button"
            onClick={() => onChange(option.key)}
            className={`rounded-lg px-3.5 py-1.5 text-sm font-medium transition ${
              isActive
                ? 'bg-slate-900 text-white shadow-sm'
                : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
            }`}
          >
            {option.label}
            <span
              className={`ml-1.5 rounded-full px-1.5 py-0.5 text-xs ${
                isActive
                  ? 'bg-slate-700 text-slate-100'
                  : 'bg-slate-100 text-slate-600'
              }`}
            >
              {count}
            </span>
          </button>
        );
      })}
    </div>
  );
}
