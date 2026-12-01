type AssistantDrawerProps = {
  open: boolean;
  onClose: () => void;
};

export function AssistantDrawer({ open, onClose }: AssistantDrawerProps) {
  if (!open) {
    return null;
  }
  return (
    <aside className="assistant-drawer" aria-label="Store assistant">
      <button type="button" onClick={onClose} aria-label="Close assistant">×</button>
      <p className="eyebrow">SHOPSTREAM ASSISTANT</p>
      <h2>How can I help?</h2>
      <p>Ask about products, fit, or finding the right gift.</p>
    </aside>
  );
}
