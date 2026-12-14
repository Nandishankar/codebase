export default function Brand() {
  return (
    <a href="/" className="flex items-center gap-2 text-primary font-bold text-lg tracking-tight">
      <svg
        xmlns="http://www.w3.org/2000/svg"
        className="h-8 w-8"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
        aria-hidden="true"
      >
        <rect width="18" height="18" x="3" y="3" rx="2" ry="2" />
        <path d="M3 9l18 6" />
      </svg>
      <span>CustodyMesh</span>
    </a>
  );
}
