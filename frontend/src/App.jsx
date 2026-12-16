import { useCallback, useEffect, useMemo, useState } from 'react';
import { getCars } from './api/carApi';
import AvailabilityFilter from './components/AvailabilityFilter';
import CarDetails from './components/CarDetails';
import CarList from './components/CarList';
import SearchBar from './components/SearchBar';

function App() {
  const [cars, setCars] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [searchQuery, setSearchQuery] = useState('');
  const [availabilityFilter, setAvailabilityFilter] = useState('ALL');
  const [selectedCar, setSelectedCar] = useState(null);

  const loadCars = useCallback(() => {
    setLoading(true);
    setError('');
    getCars()
      .then((data) => setCars(Array.isArray(data) ? data : []))
      .catch(() => setError('Unable to load cars. Please verify the Spring Boot backend is running on port 8080.'))
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    loadCars();
  }, [loadCars]);

  const counts = useMemo(() => {
    const available = cars.filter((c) => c.available).length;
    return {
      ALL: cars.length,
      AVAILABLE: available,
      UNAVAILABLE: cars.length - available,
    };
  }, [cars]);

  const filteredCars = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();

    return cars.filter((car) => {
      if (availabilityFilter === 'AVAILABLE' && !car.available) return false;
      if (availabilityFilter === 'UNAVAILABLE' && car.available) return false;

      if (!query) return true;

      return (
        car.brand?.toLowerCase().includes(query) ||
        car.model?.toLowerCase().includes(query) ||
        car.registrationNumber?.toLowerCase().includes(query) ||
        car.carId?.toLowerCase().includes(query)
      );
    });
  }, [cars, searchQuery, availabilityFilter]);

  const hasActiveFilters = searchQuery.trim() !== '' || availabilityFilter !== 'ALL';

  const resetFilters = () => {
    setSearchQuery('');
    setAvailabilityFilter('ALL');
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl flex-col gap-2 px-4 py-6 sm:px-6 lg:px-8">
          <p className="text-xs font-semibold uppercase tracking-wider text-blue-600">
            Car Rental Management System 2.0
          </p>
          <h1 className="text-3xl font-bold tracking-tight text-slate-900">
            Vehicle Catalog
          </h1>
          <p className="text-sm text-slate-600">
            Browse available vehicles, compare daily rates and security deposits, and inspect specifications.
          </p>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-8 sm:px-6 lg:px-8">
        <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
          <SearchBar value={searchQuery} onChange={setSearchQuery} />
          <AvailabilityFilter
            value={availabilityFilter}
            onChange={setAvailabilityFilter}
            counts={counts}
          />
        </div>

        {loading && (
          <div className="mt-8 grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
            {[1, 2, 3].map((n) => (
              <div
                key={n}
                className="h-56 animate-pulse rounded-2xl border border-slate-200 bg-white p-6"
              >
                <div className="h-4 w-20 rounded bg-slate-200" />
                <div className="mt-3 h-6 w-40 rounded bg-slate-200" />
                <div className="mt-6 h-16 rounded-xl bg-slate-100" />
                <div className="mt-5 h-10 rounded-xl bg-slate-200" />
              </div>
            ))}
          </div>
        )}

        {!loading && error && (
          <div className="mt-8 rounded-2xl border border-rose-200 bg-rose-50 p-6 text-rose-800">
            <p className="font-semibold">Failed to load vehicle catalog</p>
            <p className="mt-1 text-sm">{error}</p>
            <button
              type="button"
              onClick={loadCars}
              className="mt-4 rounded-xl bg-rose-700 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-800"
            >
              Retry
            </button>
          </div>
        )}

        {!loading && !error && (
          <CarList
            cars={filteredCars}
            onSelectCar={setSelectedCar}
            hasActiveFilters={hasActiveFilters}
            onResetFilters={resetFilters}
          />
        )}
      </main>

      <CarDetails car={selectedCar} onClose={() => setSelectedCar(null)} />
    </div>
  );
}

export default App;
