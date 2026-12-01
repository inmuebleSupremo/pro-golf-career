/** One symmetric corridor-focus curve for full holes and the wider physical green camera. */
export function StageSideFocusGradient({
  id,
  shade,
  putting = false,
}: {
  id: string;
  shade: string;
  putting?: boolean;
}) {
  // A putting green occupies more of the stage than a full hole, so its clear centre is wider.
  const clearEdge = putting ? 0.35 : 0.42;
  // Keep the putting camera's existing shoulders. Full holes use a sampled, continuous
  // curve with no dark outer plateau or steep joins between a handful of stops.
  const positions = putting
    ? [0, 0.095, 0.203, 0.287, clearEdge]
    : Array.from({ length: 85 }, (_, index) => index / 200);
  const opacities = putting
    ? [0.828, 0.72, 0.522, 0.162, 0]
    : positions.map((offset) => {
        const distance = 1 - offset / clearEdge;
        const eased = distance * distance;
        const base = (0.9 * 1.025 * eased) / (eased + 0.025);
        // Add darkness only in the outer third, easing to zero at its inner boundary.
        const outer = Math.max(0, 1 - offset / (clearEdge / 3));
        return base + 0.03 * outer * outer * (3 - 2 * outer);
      });
  const stops = [
    ...positions.map((offset, index) => ({ offset, opacity: opacities[index] })),
    { offset: 1 - clearEdge, opacity: 0 },
    ...positions
      .slice(0, -1)
      .reverse()
      .map((offset, index) => ({
        offset: 1 - offset,
        opacity: opacities[opacities.length - 2 - index],
      })),
  ];
  return (
    <linearGradient id={id} x1="0" y1="0" x2="1" y2="0">
      {stops.map(({ offset, opacity }) => (
        <stop
          key={offset}
          offset={offset.toFixed(3)}
          stopColor={shade}
          stopOpacity={opacity.toFixed(putting ? 3 : 4)}
        />
      ))}
    </linearGradient>
  );
}
