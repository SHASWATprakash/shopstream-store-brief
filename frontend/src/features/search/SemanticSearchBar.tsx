import { useState, type FormEvent } from 'react';

type SemanticSearchBarProps = {
  onSearch: (query: string) => void | Promise<void>;
};

export function SemanticSearchBar({ onSearch }: SemanticSearchBarProps) {
  const [query, setQuery] = useState('');

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const normalizedQuery = query.trim();
    if (normalizedQuery) {
      void onSearch(normalizedQuery);
    }
  }

  return (
    <form className="search-form" onSubmit={submit}>
      <label className="sr-only" htmlFor="store-search">Describe what you’re looking for</label>
      <span className="search-icon" aria-hidden="true">⌕</span>
      <input
        id="store-search"
        name="query"
        maxLength={300}
        required
        value={query}
        onChange={(event) => setQuery(event.target.value)}
        placeholder="Try “a cozy layer for cool mornings”…"
      />
      <button type="submit">Explore <span aria-hidden="true">↗</span></button>
    </form>
  );
}
