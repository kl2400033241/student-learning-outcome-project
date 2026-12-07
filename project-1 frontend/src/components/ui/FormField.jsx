import { useId } from 'react';

/** Label + input/select/textarea + optional hint. Pass `as="select"` or `as="textarea"`. */
export default function FormField({ label, hint, as = 'input', children, ...props }) {
  const id = useId();
  const Control = as;
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <Control id={id} className="input" {...props}>
        {children}
      </Control>
      {hint && <span className="hint">{hint}</span>}
    </div>
  );
}
