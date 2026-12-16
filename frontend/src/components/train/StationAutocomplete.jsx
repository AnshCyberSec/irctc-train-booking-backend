import { useState, useRef, useEffect } from 'react';
import { POPULAR_STATIONS } from '../../utils/constants';

export const StationAutocomplete = ({
  label,
  value,
  onChange,
  placeholder = 'Search station...',
  error,
  required = false,
}) => {
  const [query, setQuery] = useState(value || '');
  const [isOpen, setIsOpen] = useState(false);
  const containerRef = useRef(null);

  useEffect(() => {
    setQuery(value || '');
  }, [value]);

  useEffect(() => {
    const handleClickOutside = (e) => {
      if (containerRef.current && !containerRef.current.contains(e.target)) {
        setIsOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const filtered = POPULAR_STATIONS.filter((station) => {
    const q = query.toLowerCase();
    return (
      station.code.toLowerCase().includes(q) ||
      station.name.toLowerCase().includes(q) ||
      station.city.toLowerCase().includes(q)
    );
  });

  const handleSelect = (station) => {
    setQuery(`${station.code} - ${station.name}`);
    onChange(station.code);
    setIsOpen(false);
  };

  const handleInputChange = (e) => {
    const val = e.target.value;
    setQuery(val);
    setIsOpen(true);
    const matched = POPULAR_STATIONS.find(
      (s) => s.code.toLowerCase() === val.toLowerCase()
    );
    if (matched) {
      onChange(matched.code);
    }
  };

  return (
    <div className="w-full relative" ref={containerRef}>
      {label && (
        <label className="block text-sm font-medium text-[var(--color-text-secondary)] mb-1.5">
          {label}
          {required && <span className="text-[var(--color-error)] ml-0.5">*</span>}
        </label>
      )}
      <input
        type="text"
        value={query}
        onChange={handleInputChange}
        onFocus={() => setIsOpen(true)}
        placeholder={placeholder}
        className={`
          w-full px-4 py-2.5 rounded-[var(--radius-md)]
          bg-[var(--color-bg-secondary)]
          border ${error ? 'border-[var(--color-error)]' : 'border-[var(--color-border-light)]'}
          text-[var(--color-text-primary)]
          placeholder:text-[var(--color-text-muted)]
          focus:outline-none focus:border-[var(--color-accent)]
          focus:ring-2 focus:ring-[var(--color-accent)]/20
          transition-all
        `}
      />
      {isOpen && filtered.length > 0 && (
        <div className="absolute z-50 w-full mt-1 glass-card max-h-60 overflow-y-auto">
          {filtered.map((station) => (
            <button
              key={station.code}
              type="button"
              onClick={() => handleSelect(station)}
              className="w-full px-4 py-2.5 text-left hover:bg-[var(--color-bg-elevated)] transition-colors flex items-center justify-between"
            >
              <div>
                <span className="font-mono font-semibold text-[var(--color-accent)]">
                  {station.code}
                </span>
                <span className="text-sm text-[var(--color-text-secondary)] ml-2">
                  {station.name}
                </span>
              </div>
              <span className="text-xs text-[var(--color-text-muted)]">
                {station.city}
              </span>
            </button>
          ))}
        </div>
      )}
      {error && (
        <p className="mt-1.5 text-xs text-[var(--color-error)]">{error}</p>
      )}
    </div>
  );
};