import { useEffect, useRef, useState, type ChangeEvent, type FormEvent } from 'react';

type SemanticSearchBarProps = {
  onSearch: (query: string) => void | Promise<void>;
  onClear: () => void | Promise<void>;
};

export function SemanticSearchBar({ onSearch, onClear }: SemanticSearchBarProps) {
  const [query, setQuery] = useState('');
  const timer = useRef<number | undefined>(undefined);
  const pendingQuery = useRef('');
  const lastDebouncedQuery = useRef('');
  const onSearchRef = useRef(onSearch);
  const onClearRef = useRef(onClear);

  useEffect(() => {
    onSearchRef.current = onSearch;
    onClearRef.current = onClear;
  }, [onSearch, onClear]);

  useEffect(() => () => {
    if (timer.current !== undefined) window.clearTimeout(timer.current);
  }, []);

  function cancelScheduledSearch() {
    if (timer.current !== undefined) {
      window.clearTimeout(timer.current);
      timer.current = undefined;
    }
    pendingQuery.current = '';
  }

  function changeQuery(event: ChangeEvent<HTMLInputElement>) {
    const nextQuery = event.target.value;
    setQuery(nextQuery);
    cancelScheduledSearch();
    lastDebouncedQuery.current = '';

    const normalizedQuery = nextQuery.trim();
    if (!normalizedQuery) {
      if (query.trim()) void onClearRef.current();
      return;
    }

    pendingQuery.current = normalizedQuery;
    timer.current = window.setTimeout(() => {
      timer.current = undefined;
      pendingQuery.current = '';
      lastDebouncedQuery.current = normalizedQuery;
      void onSearchRef.current(normalizedQuery);
    }, 250);
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const normalizedQuery = query.trim();
    const shouldSkipDuplicate = normalizedQuery !== ''
      && pendingQuery.current === ''
      && lastDebouncedQuery.current === normalizedQuery;
    cancelScheduledSearch();

    if (!normalizedQuery) {
      lastDebouncedQuery.current = '';
      void onClearRef.current();
      return;
    }

    if (shouldSkipDuplicate) {
      lastDebouncedQuery.current = '';
      return;
    }
    lastDebouncedQuery.current = '';
    void onSearchRef.current(normalizedQuery);
  }

  return (
    <form className="search-form" onSubmit={submit}>
      <label className="sr-only" htmlFor="store-search">Describe what you’re looking for</label>
      <span className="search-icon" aria-hidden="true">⌕</span>
      <input
        id="store-search"
        name="query"
        maxLength={300}
        value={query}
        onChange={changeQuery}
        placeholder="Try “a cozy layer for cool mornings”…"
      />
      <button type="submit">Explore <span aria-hidden="true">↗</span></button>
    </form>
  );
}
