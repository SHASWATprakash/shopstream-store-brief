type ErrorBannerProps = {
  message: string;
};

export function ErrorBanner({ message }: ErrorBannerProps) {
  return (
    <div className="error-banner" role="alert">
      <strong>We couldn’t load your results.</strong>
      <span>{message}</span>
    </div>
  );
}
