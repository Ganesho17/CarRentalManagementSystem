export default function SearchBar({ value, onChange }) {
  return (
    <div className="relative flex-1">
      <label htmlFor="car-search" className="sr-only">
        Search by brand, model, or registration number
      </label>
      <input
        id="car-search"
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder="Search by brand, model, or registration number..."
        className="w-full rounded-xl border border-slate-300 bg-white px-4 py-2.5 pr-20 text-sm text-slate-900 placeholder-slate-400 shadow-sm transition focus:border-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-600/20"
      />
      {value && (
        <button
          type="button"
          onClick={() => onChange('')}
          className="absolute right-2.5 top-1/2 -translate-y-1/2 rounded-lg px-2.5 py-1 text-xs font-medium text-slate-500 hover:bg-slate-100 hover:text-slate-800"
        >
          Clear
        </button>
      )}
    </div>
  );
}
