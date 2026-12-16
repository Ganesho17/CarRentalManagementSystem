import { useEffect } from 'react';
import { formatINR } from '../utils/formatters';

export default function CarDetails({ car, onClose }) {
  useEffect(() => {
    if (!car) return undefined;
    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        onClose();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [car, onClose]);

  if (!car) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-xs"
      role="dialog"
      aria-modal="true"
      aria-labelledby="car-details-title"
      onClick={onClose}
    >
      <div
        className="w-full max-w-lg rounded-2xl bg-white p-6 shadow-xl"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-4 border-b border-slate-200 pb-4">
          <div>
            <span className="inline-block rounded-md bg-slate-100 px-2 py-0.5 font-mono text-xs font-medium text-slate-600">
              {car.carId}
            </span>
            <h2 id="car-details-title" className="mt-2 text-2xl font-bold text-slate-900">
              {car.brand} {car.model}
            </h2>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Close car details"
            className="rounded-lg p-1.5 text-slate-500 hover:bg-slate-100 hover:text-slate-800"
          >
            ✕
          </button>
        </div>

        <dl className="mt-5 space-y-3 text-sm">
          <div className="flex justify-between border-b border-slate-100 pb-2.5">
            <dt className="text-slate-500">Registration Number</dt>
            <dd className="font-mono font-semibold text-slate-900">{car.registrationNumber}</dd>
          </div>
          <div className="flex justify-between border-b border-slate-100 pb-2.5">
            <dt className="text-slate-500">Availability</dt>
            <dd>
              <span
                className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                  car.available
                    ? 'bg-emerald-50 text-emerald-700'
                    : 'bg-rose-50 text-rose-700'
                }`}
              >
                {car.available ? 'Available for Rent' : 'Currently Unavailable'}
              </span>
            </dd>
          </div>
          <div className="flex justify-between border-b border-slate-100 pb-2.5">
            <dt className="text-slate-500">Daily Rental Rate</dt>
            <dd className="font-bold text-slate-900">{formatINR(car.dailyRate)} / day</dd>
          </div>
          <div className="flex justify-between pb-1">
            <dt className="text-slate-500">Security Deposit</dt>
            <dd className="font-semibold text-slate-900">{formatINR(car.securityDeposit)}</dd>
          </div>
        </dl>

        <div className="mt-6 flex justify-end">
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl bg-slate-900 px-5 py-2.5 text-sm font-semibold text-white hover:bg-slate-800"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
}
