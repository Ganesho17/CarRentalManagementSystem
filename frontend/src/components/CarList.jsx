import CarCard from './CarCard';

export default function CarList({ cars, onSelectCar, hasActiveFilters, onResetFilters }) {
  if (cars.length === 0) {
    return (
      <div className="mt-8 rounded-2xl border border-dashed border-slate-300 bg-white p-10 text-center">
        <h3 className="text-lg font-semibold text-slate-900">
          {hasActiveFilters ? 'No matching cars found' : 'No cars in inventory'}
        </h3>
        <p className="mt-1 text-sm text-slate-600">
          {hasActiveFilters
            ? 'Try adjusting your search query or availability filter.'
            : 'Add cars via the backend API to see them listed here.'}
        </p>
        {hasActiveFilters && (
          <button
            type="button"
            onClick={onResetFilters}
            className="mt-4 rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            Reset Filters
          </button>
        )}
      </div>
    );
  }

  return (
    <div className="mt-6 grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
      {cars.map((car) => (
        <CarCard key={car.carId} car={car} onSelect={onSelectCar} />
      ))}
    </div>
  );
}
