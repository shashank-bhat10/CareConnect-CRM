import { FormEvent, useState } from "react";
import { api, send } from "./api";
export default function CommunicationForm({
  patientId,
  onSaved,
}: {
  patientId: number;
  onSaved: () => void;
}) {
  const [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const form = e.currentTarget;
    setBusy(true);
    setError("");
    try {
      const data = Object.fromEntries(new FormData(form));
      await api("/communications", send("POST", { ...data, patientId }));
      form.reset();
      onSaved();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <section className="panel details">
      <h2>Record communication</h2>
      <p className="muted">
        Log a fictional service contact. This does not send a message.
      </p>
      {error && (
        <div className="error" role="alert">
          {error}
        </div>
      )}
      <form onSubmit={submit}>
        <label>
          Communication channel
          <select name="type">
            <option>PHONE</option>
            <option>EMAIL</option>
            <option>IN_PERSON</option>
            <option>SMS</option>
          </select>
        </label>
        <label>
          Communication notes
          <input name="notes" required maxLength={2000} />
        </label>
        <div className="form-actions">
          <button className="primary" disabled={busy}>
            {busy ? "Saving…" : "Record communication"}
          </button>
        </div>
      </form>
    </section>
  );
}
