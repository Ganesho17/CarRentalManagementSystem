import { formatINR } from '../utils/formatters';

export default function CarCard({ car, onSelect }) {
  return (
    <article className="flex flex-col justify-between rounded-2xl border border-slate-200 bg-white p-6 shadow-sm transition hover:-translate-y-0.5 hover:shadow-md">
      <div>
        <div className="flex items-start justify-between gap-3">
          <div>
            <span className="inline-block rounded-md bg-slate-100 px-2 py-0.5 font-mono text-xs font-medium text-slate-600">
              {car.carId}
            </span>
            <h2 className="mt-2 text-xl font-bold text-slate-900">
              {car.brand} {car.model}
            </h2>
          </div>

          <span
            className={`shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${
              car.available
                ? 'bg-emerald-50 text-emerald-700 ring-1 ring-emerald-600/20'
                : 'bg-rose-50 text-rose-700 ring-1 ring-rose-600/20'
            }`}
          >
            {car.available ? 'Available' : 'Unavailable'}
          </span>
        </div>

        <p className="mt-2 text-sm text-slate-600">
          Reg. No:{' '}
          <span className="font-mono font-medium text-slate-800">
            {car.registrationNumber}
          </span>
        </p>

        <div className="mt-5 grid grid-cols-2 gap-3 rounded-xl bg-slate-50 p-3.5">
          <div>
            <p className="text-xs font-medium uppercase tracking-wide text-slate-500">
              Daily Rate
            </p>
            <p className="mt-0.5 text-base font-bold text-slate-900">
              {formatINR(car.dailyRate)}
              <span className="text-xs font-normal text-slate-500"> / day</span>
            </p>
          </div>
          <div>
            <p className="text-xs font-medium uppercase tracking-wide text-slate-500">
              Deposit
            </p>
            <p className="mt-0.5 text-base font-semibold text-slate-800">
              {formatINR(car.securityDeposit)}
            </p>
          </div>
        </div>
      </div>

      <button
        type="button"
        onClick={() => onSelect(car)}
        className="mt-5 w-full rounded-xl bg-slate-900 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-800 focus:outline-none focus:ring-2 focus:ring-slate-900/30"
      >
        View Details
      </button>
    </article>
  );
}
