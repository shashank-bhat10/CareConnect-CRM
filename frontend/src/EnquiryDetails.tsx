import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api, flatten, Row } from "./api";
export default function EnquiryDetails() {
  const { id } = useParams();
  const [row, setRow] = useState<Row | null>(null),
    [error, setError] = useState("");
  useEffect(() => {
    api("/enquiries/" + id)
      .then((r) => setRow(flatten(r)))
      .catch((e) => setError(e.message));
  }, [id]);
  if (error)
    return (
      <div role="alert" className="error">
        {error}
      </div>
    );
  if (!row)
    return (
      <div role="status" className="loading">
        Loading enquiry…
      </div>
    );
  return (
    <>
      <Link className="back-link" to="/enquiries">
        ← Enquiry directory
      </Link>
      <div className="page-heading">
        <div>
          <p className="eyebrow">ENQUIRY #{row.id}</p>
          <h1>{row.reason}</h1>
          <p className="muted">Service coordination enquiry</p>
        </div>
        <span className="status">{row.status.replaceAll("_", " ")}</span>
      </div>
      <section className="panel details">
        <h2>Enquiry details</h2>
        <dl>
          {[
            "source",
            "priority",
            "departmentId",
            "assignedUserId",
            "createdAt",
            "closedAt",
          ].map((k) => (
            <div key={k}>
              <dt>{k.replace(/([A-Z])/g, " $1")}</dt>
              <dd>{row[k] || "—"}</dd>
            </div>
          ))}
        </dl>
        <p>{row.notes || "No notes recorded."}</p>
        <Link to={"/patients/" + row.patientId}>
          View patient #{row.patientId} and activity history →
        </Link>
      </section>
    </>
  );
}
