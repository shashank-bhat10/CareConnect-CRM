import {
  useEffect,
  useState,
  createContext,
  useContext,
  FormEvent,
} from "react";
import {
  Routes,
  Route,
  NavLink,
  Navigate,
  Link,
  useParams,
  useNavigate,
} from "react-router-dom";
import {
  HeartPulse,
  LayoutDashboard,
  Users,
  MessageSquare,
  CalendarDays,
  ListChecks,
  ShieldCheck,
  Settings,
  LogOut,
  Plus,
  ArrowUpRight,
  Search,
  ChevronRight,
  Activity,
  X,
  Menu,
} from "lucide-react";
import { api, send, flatten, Row } from "./api";
import EnquiryDetails from "./EnquiryDetails";
import CommunicationForm from "./CommunicationForm";

type Session = { user: Row | null; setUser: (u: Row | null) => void };
const Auth = createContext<Session>({ user: null, setUser: () => {} });
export const pretty = (raw: string) => {
  const s = /^[A-Z_]+$/.test(raw) ? raw.toLowerCase() : raw;
  return s
    .replace(/([A-Z])/g, " $1")
    .replaceAll("_", " ")
    .replace(/^./, (c) => c.toUpperCase());
};
const date = (s: string) =>
  s
    ? new Date(s).toLocaleString("en-IN", {
        dateStyle: "medium",
        timeStyle: "short",
      })
    : "—";
export function Protected({ children }: { children: React.ReactNode }) {
  return sessionStorage.getItem("token") ? (
    children
  ) : (
    <Navigate to="/login" replace />
  );
}

export default function App() {
  const [user, setUser] = useState<Row | null>(null),
    [ready, setReady] = useState(false),
    [authError, setAuthError] = useState("");
  useEffect(() => {
    const expire = () => {
      setUser(null);
      setReady(true);
    };
    window.addEventListener("auth-expired", expire);
    if (sessionStorage.getItem("token"))
      api("/users/me")
        .then((u) => setUser(flatten(u)))
        .catch((e) => {
          setAuthError(e.message);
          sessionStorage.removeItem("token");
        })
        .finally(() => setReady(true));
    else setReady(true);
    return () => window.removeEventListener("auth-expired", expire);
  }, []);
  if (!ready) return <div className="loading">Opening your workspace…</div>;
  return (
    <Auth.Provider value={{ user, setUser }}>
      <Routes>
        <Route
          path="/login"
          element={
            user ? <Navigate to="/" /> : <Login initialError={authError} />
          }
        />
        <Route
          path="/*"
          element={
            <Protected>
              <Shell />
            </Protected>
          }
        />
      </Routes>
    </Auth.Provider>
  );
}
export function Login({ initialError = "" }: { initialError?: string }) {
  const { setUser } = useContext(Auth);
  const [error, setError] = useState(initialError),
    [busy, setBusy] = useState(false);
  const nav = useNavigate();
  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setBusy(true);
    setError("");
    const f = new FormData(e.currentTarget);
    try {
      const r = await api("/auth/login", send("POST", Object.fromEntries(f)));
      sessionStorage.setItem("token", r.token);
      setUser(flatten(r.user));
      nav("/");
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="login">
      <section className="login-story">
        <div className="brand">
          <HeartPulse />
          CareConnect<span>CRM</span>
        </div>
        <div>
          <p className="eyebrow">CONNECTED CARE, CONSIDERED SERVICE</p>
          <h1>
            Every enquiry.
            <br />A clearer next step.
          </h1>
          <p>
            One workspace for patient enquiries, appointments and follow-ups.
            Built around the people coordinating care.
          </p>
          <div className="story-line">
            <span>01</span> Capture enquiries <ChevronRight />
            <span>02</span> Coordinate visits <ChevronRight />
            <span>03</span> Follow through
          </div>
        </div>
        <small>Portfolio demonstration · Fictional data only</small>
      </section>
      <section className="login-panel">
        <div className="login-card">
          <span className="label">YOUR CARE WORKSPACE</span>
          <h2>Welcome back</h2>
          <p className="muted">Sign in to CareConnect CRM.</p>
          {error && (
            <div role="alert" className="error">
              {error}
            </div>
          )}
          <form onSubmit={submit}>
            <label>
              Email address
              <input
                name="email"
                type="email"
                required
                autoComplete="username"
                placeholder="admin1@example.com"
              />
            </label>
            <label>
              Password
              <input
                name="password"
                type="password"
                required
                autoComplete="current-password"
              />
            </label>
            <button className="primary" disabled={busy}>
              {busy ? "Signing in…" : "Sign in to workspace"}{" "}
              <ArrowUpRight size={17} />
            </button>
          </form>
          <aside className="notice">
            Synthetic-data environment. Use the demo password configured by your
            administrator. Never enter real patient information.
          </aside>
        </div>
      </section>
    </div>
  );
}
function Shell() {
  const { user, setUser } = useContext(Auth);
  const [open, setOpen] = useState(false);
  const admin = user?.role === "ADMIN";
  const items = [
    ["/", "Overview", LayoutDashboard],
    ["/patients", "Patients", Users],
    ["/enquiries", "Enquiries", MessageSquare],
    ["/appointments", "Appointments", CalendarDays],
    ["/follow-ups", "Follow-ups", ListChecks],
    ...(admin
      ? [
          ["/audit-logs", "Audit history", ShieldCheck],
          ["/users", "User management", Settings],
        ]
      : []),
  ];
  return (
    <div className="app">
      <aside className={"sidebar " + (open ? "open" : "")}>
        <Link to="/" className="brand">
          <HeartPulse />
          CareConnect<span>CRM</span>
        </Link>
        <div className="workspace-label">PATIENT SERVICES</div>
        <nav>
          {items.map(([url, label, Icon]: any) => (
            <NavLink
              key={url}
              to={url}
              end={url === "/"}
              onClick={() => setOpen(false)}
            >
              <Icon size={19} />
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="demo-mark">
            <span /> SYNTHETIC DATA ONLY
          </div>
          <p>A portfolio project in patient-service coordination.</p>
          <div className="profile">
            <div className="avatar">
              {user?.fullName
                ?.split(" ")
                .map((n: string) => n[0])
                .slice(0, 2)
                .join("") || "CC"}
            </div>
            <div>
              <strong>{user?.fullName}</strong>
              <small>{pretty(user?.role || "")}</small>
            </div>
            <button
              aria-label="Sign out"
              onClick={() => {
                sessionStorage.removeItem("token");
                setUser(null);
              }}
            >
              <LogOut size={18} />
            </button>
          </div>
        </div>
      </aside>
      <div className="main">
        <header className="topbar">
          <button
            className="mobile-menu"
            aria-label="Toggle navigation"
            onClick={() => setOpen(!open)}
          >
            <Menu />
          </button>
          <span>
            CareConnect <ChevronRight size={13} /> Patient services workspace
          </span>
          <span className="system-state">
            <i /> Demo environment
          </span>
        </header>
        <main>
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/patients/:id" element={<PatientDetails />} />
            <Route path="/enquiries/:id" element={<EnquiryDetails />} />
            {[
              "patients",
              "enquiries",
              "appointments",
              "follow-ups",
              "audit-logs",
              "users",
            ].map((resource) => (
              <Route
                key={resource}
                path={"/" + resource}
                element={
                  ["users", "audit-logs"].includes(resource) && !admin ? (
                    <Navigate to="/" />
                  ) : (
                    <ResourcePage key={resource} resource={resource} />
                  )
                }
              />
            ))}
            <Route path="*" element={<Navigate to="/" />} />
          </Routes>
        </main>
        <footer>
          CareConnect CRM{" "}
          <span>Workflow demonstration · No clinical decision-making</span>
        </footer>
      </div>
    </div>
  );
}
export function Dashboard() {
  const [data, setData] = useState<any>(null),
    [error, setError] = useState("");
  const [revision, setRevision] = useState(0);
  useEffect(() => {
    let live = true;
    setError("");
    api("/dashboard/summary")
      .then((d) => {
        if (live) setData(d);
      })
      .catch((e) => {
        if (live) setError(e.message);
      });
    return () => {
      live = false;
    };
  }, [revision]);
  if (error)
    return (
      <div role="alert" className="error">
        {error}
        <button onClick={() => setRevision(revision + 1)}>Try again</button>
      </div>
    );
  if (!data)
    return (
      <div role="status" className="loading">
        Loading your service overview…
      </div>
    );
  const metrics = [
    [
      "Active patients",
      data.activePatients,
      Users,
      "Patient records",
      "patients",
    ],
    [
      "New enquiries",
      data.newEnquiries,
      MessageSquare,
      "Awaiting first contact",
      "enquiries",
    ],
    [
      "Upcoming appointments",
      data.scheduledAppointments,
      CalendarDays,
      "Scheduled or confirmed",
      "appointments",
    ],
    [
      "Overdue follow-ups",
      data.overdueFollowUps,
      ListChecks,
      "Pending past due date",
      "follow-ups",
    ],
  ];
  return (
    <>
      <div className="page-heading">
        <div>
          <p className="eyebrow">SERVICE AT A GLANCE</p>
          <h1>Workspace overview</h1>
          <p className="muted">
            A clearer view of your patient-service workflow.
          </p>
        </div>
        <span className="date-chip">
          {new Date().toLocaleDateString("en-IN", {
            weekday: "short",
            day: "numeric",
            month: "long",
            year: "numeric",
          })}
        </span>
      </div>
      <div className="intro-band">
        <div className="band-icon">
          <HeartPulse />
        </div>
        <div>
          <strong>Good coordination starts with visibility.</strong>
          <p>
            Review open enquiries, keep appointments moving, and close the loop
            on follow-ups.
          </p>
        </div>
        <Link to="/enquiries">
          View enquiries <ArrowUpRight size={17} />
        </Link>
      </div>
      <div className="metrics">
        {metrics.map(([label, value, Icon, note, url]: any) => (
          <Link to={"/" + url} className="metric" key={label}>
            <div>
              <span>{label}</span>
              <Icon size={20} />
            </div>
            <strong>{value}</strong>
            <small>
              {note}
              <ArrowUpRight size={15} />
            </small>
          </Link>
        ))}
      </div>
      <div className="dashboard-grid">
        <section className="panel department-panel">
          <div className="panel-title">
            <div>
              <h2>Enquiries by department</h2>
              <p>All recorded enquiries in your scope</p>
            </div>
            <MessageSquare size={19} />
          </div>
          <div className="bars">
            {Object.entries(data.enquiriesByDepartment).map(
              ([label, value]: any, i) => (
                <div className="bar-row" key={label}>
                  <div>
                    <span>
                      <i className={"dot color-" + i} />
                      {label}
                    </span>
                    <strong>{value}</strong>
                  </div>
                  <div className="track">
                    <div
                      style={{
                        width: `${(value / Math.max(1, ...(Object.values(data.enquiriesByDepartment) as number[]))) * 100}%`,
                      }}
                    />
                  </div>
                </div>
              ),
            )}
          </div>
        </section>
        <section className="panel">
          <div className="panel-title">
            <div>
              <h2>Appointment outcomes</h2>
              <p>Recorded visit status</p>
            </div>
            <CalendarDays size={19} />
          </div>
          <div className="outcomes">
            {Object.entries(data.appointmentStatuses).map(
              ([label, value]: any) => (
                <div key={label}>
                  <span className={"status " + label.toLowerCase()}>
                    {pretty(label)}
                  </span>
                  <strong>{value}</strong>
                </div>
              ),
            )}
          </div>
          <div className="panel-foot">
            {data.completedAppointments} completed <span>·</span>{" "}
            {data.missedAppointments} missed
          </div>
        </section>
        <section className="panel">
          <div className="panel-title">
            <div>
              <h2>Enquiry trend</h2>
              <p>Monthly intake · generated dataset</p>
            </div>
            <Activity size={19} />
          </div>
          <div className="trend" aria-label="Monthly enquiry counts">
            {Object.entries(data.monthlyEnquiries).map(
              ([month, count]: any) => (
                <div key={month}>
                  <strong>{count}</strong>
                  <div
                    style={{
                      height: `${(count / Math.max(1, ...(Object.values(data.monthlyEnquiries) as number[]))) * 100}px`,
                    }}
                  />
                  <small>
                    {new Date(month + "-02").toLocaleDateString("en-IN", {
                      month: "short",
                    })}
                  </small>
                </div>
              ),
            )}
          </div>
        </section>
        <section className="panel">
          <div className="panel-title">
            <div>
              <h2>Recent patient activity</h2>
              <p>Latest communication records</p>
            </div>
            <Link to="/patients">
              View patients <ArrowUpRight size={14} />
            </Link>
          </div>
          <div className="activity-list">
            {data.recentActivity.length ? (
              data.recentActivity.slice(0, 4).map((a: any, i: number) => (
                <div key={i}>
                  <span className="activity-icon">
                    <MessageSquare size={16} />
                  </span>
                  <div>
                    <Link to={"/patients/" + a.patientId}>
                      Patient #{a.patientId} · {pretty(a.type)}
                    </Link>
                    <p>{a.notes}</p>
                    <small>{date(a.createdAt)}</small>
                  </div>
                </div>
              ))
            ) : (
              <p className="empty">No activity recorded yet.</p>
            )}
          </div>
        </section>
      </div>
    </>
  );
}

const definitions: Record<
  string,
  { columns: string[]; status: string[]; title: string }
> = {
  patients: {
    title: "Patients",
    columns: ["fullName", "email", "departmentId", "status"],
    status: ["ACTIVE", "INACTIVE"],
  },
  enquiries: {
    title: "Enquiries",
    columns: ["patientId", "reason", "priority", "assignedUserId", "status"],
    status: [
      "NEW",
      "CONTACTED",
      "QUALIFIED",
      "APPOINTMENT_SCHEDULED",
      "CLOSED",
      "CANCELLED",
    ],
  },
  appointments: {
    title: "Appointments",
    columns: ["patientId", "doctorId", "startsAt", "type", "status"],
    status: ["SCHEDULED", "CONFIRMED", "COMPLETED", "CANCELLED", "MISSED"],
  },
  "follow-ups": {
    title: "Follow-ups",
    columns: [
      "patientId",
      "assignedUserId",
      "dueAt",
      "communicationType",
      "status",
    ],
    status: ["PENDING", "COMPLETED", "CANCELLED"],
  },
  "audit-logs": {
    title: "Audit history",
    columns: ["userId", "action", "entityType", "entityId", "createdAt"],
    status: [],
  },
  users: {
    title: "User management",
    columns: ["fullName", "email", "role", "departmentId", "active"],
    status: [],
  },
};
export function ResourcePage({ resource }: { resource: string }) {
  const { user } = useContext(Auth),
    canWrite =
      !["MANAGER", "DOCTOR"].includes(user?.role || "MANAGER") &&
      resource !== "audit-logs";
  const def = definitions[resource];
  const [rows, setRows] = useState<Row[]>([]),
    [page, setPage] = useState(0),
    [total, setTotal] = useState(0),
    [search, setSearch] = useState(""),
    [status, setStatus] = useState(""),
    [department, setDepartment] = useState(""),
    [departments, setDepartments] = useState<Row[]>([]),
    [overdue, setOverdue] = useState(false),
    [today, setToday] = useState(false),
    [from, setFrom] = useState(""),
    [to, setTo] = useState(""),
    [sort, setSort] = useState("id"),
    [error, setError] = useState(""),
    [loading, setLoading] = useState(true),
    [editing, setEditing] = useState<Row | null>(null),
    [converting, setConverting] = useState<Row | null>(null),
    [revision, setRevision] = useState(0),
    [message, setMessage] = useState("");
  useEffect(() => {
    api("/departments")
      .then((d) => setDepartments(d.map(flatten)))
      .catch(() => {});
  }, []);
  useEffect(() => {
    let live = true;
    setLoading(true);
    setError("");
    const p = new URLSearchParams({ page: String(page), size: "15", sort });
    if (search) p.set("search", search);
    if (status) p.set("status", status);
    if (department) p.set("departmentId", department);
    if (overdue) p.set("overdue", "true");
    if (today) p.set("today", "true");
    if (from) p.set("from", from);
    if (to) p.set("to", to);
    api("/" + resource + "?" + p)
      .then((d) => {
        if (live) {
          setRows(d.content.map(flatten));
          setTotal(d.totalElements);
        }
      })
      .catch((e) => {
        if (live) setError(e.message);
      })
      .finally(() => {
        if (live) setLoading(false);
      });
    return () => {
      live = false;
    };
  }, [
    resource,
    page,
    search,
    status,
    department,
    overdue,
    today,
    from,
    to,
    sort,
    revision,
  ]);
  async function action(fn: () => Promise<any>, success: string) {
    setError("");
    try {
      const result = await fn();
      setMessage(typeof result === "string" ? result : success);
      setRevision((x) => x + 1);
    } catch (e) {
      setError((e as Error).message);
    }
  }
  async function notify(row: Row, failure = false) {
    await action(async () => {
      const n = flatten(
        await api(
          "/notifications/" +
            (resource === "appointments"
              ? "appointment-confirmation"
              : "follow-up-reminder"),
          send("POST", {
            [resource === "appointments" ? "appointmentId" : "followUpId"]:
              row.id,
            simulateFailure: failure,
          }),
        ),
      );
      return n.status === "FAILED"
        ? "Mock notification failed. Failure was saved; the workflow remains available."
        : "Mock notification sent and recorded.";
    }, "Notification attempt recorded.");
  }
  return (
    <>
      <div className="page-heading">
        <div>
          <p className="eyebrow">PATIENT SERVICES</p>
          <h1>{def.title}</h1>
          <p className="muted">
            {resource === "audit-logs"
              ? "Accountable actions across your workspace."
              : `Manage ${def.title.toLowerCase()} and keep the next step clear.`}
          </p>
        </div>
        {canWrite && (
          <button className="primary" onClick={() => setEditing({ id: 0 })}>
            <Plus size={17} /> Add{" "}
            {resource === "follow-ups"
              ? "follow-up"
              : resource === "users"
                ? "user"
                : resource === "enquiries"
                  ? "enquiry"
                  : resource.slice(0, -1)}
          </button>
        )}
      </div>
      {message && (
        <div role="status" className="success">
          {message}
        </div>
      )}
      {error && (
        <div role="alert" className="error">
          {error}
        </div>
      )}
      <section className="panel resource-panel">
        <div className="filters">
          <label className="search">
            <Search size={16} />
            <input
              aria-label="Search records"
              placeholder="Search records…"
              value={search}
              onChange={(e) => {
                setSearch(e.target.value);
                setPage(0);
              }}
            />
          </label>
          {def.status.length > 0 && (
            <select
              aria-label="Filter status"
              value={status}
              onChange={(e) => {
                setStatus(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All statuses</option>
              {def.status.map((s) => (
                <option key={s}>{s}</option>
              ))}
            </select>
          )}
          {["patients", "enquiries", "appointments"].includes(resource) && (
            <select
              aria-label="Filter department"
              value={department}
              onChange={(e) => {
                setDepartment(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All departments</option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.name}
                </option>
              ))}
            </select>
          )}
          <select
            aria-label="Sort records"
            value={sort}
            onChange={(e) => {
              setSort(e.target.value);
              setPage(0);
            }}
          >
            {["id", ...def.columns].map((c) => (
              <option key={c} value={c}>
                Sort: {pretty(c)}
              </option>
            ))}
          </select>
          {resource === "follow-ups" && (
            <>
              <label className="check">
                <input
                  type="checkbox"
                  checked={overdue}
                  onChange={(e) => {
                    setOverdue(e.target.checked);
                    setPage(0);
                  }}
                />{" "}
                Overdue
              </label>
              <label className="check">
                <input
                  type="checkbox"
                  checked={today}
                  onChange={(e) => {
                    setToday(e.target.checked);
                    setPage(0);
                  }}
                />{" "}
                Due today
              </label>
            </>
          )}
          {resource === "appointments" && (
            <>
              <label>
                From
                <input
                  type="date"
                  aria-label="Appointments from"
                  value={from}
                  onChange={(e) => {
                    setFrom(e.target.value);
                    setPage(0);
                  }}
                />
              </label>
              <label>
                To
                <input
                  type="date"
                  aria-label="Appointments to"
                  value={to}
                  onChange={(e) => {
                    setTo(e.target.value);
                    setPage(0);
                  }}
                />
              </label>
            </>
          )}
        </div>
        {loading ? (
          <div role="status" className="loading">
            Loading {def.title.toLowerCase()}…
          </div>
        ) : rows.length === 0 ? (
          <div className="empty">
            No matching records. Adjust your filters or add a record.
          </div>
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  {def.columns.map((c) => (
                    <th key={c}>{pretty(c)}</th>
                  ))}
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row) => (
                  <tr key={row.id}>
                    <td className="record-id">#{row.id}</td>
                    {def.columns.map((c) => (
                      <td key={c}>
                        {c === "status" ? (
                          <span
                            className={"status " + String(row[c]).toLowerCase()}
                          >
                            {pretty(row[c])}
                          </span>
                        ) : c === "departmentId" ? (
                          departments.find((d) => d.id === row[c])?.name || "—"
                        ) : c.endsWith("At") ? (
                          date(row[c])
                        ) : c === "fullName" && resource === "patients" ? (
                          <Link to={"/patients/" + row.id}>{row[c]}</Link>
                        ) : typeof row[c] === "boolean" ? (
                          String(row[c])
                        ) : (
                          (row[c] ?? "—")
                        )}
                      </td>
                    ))}
                    <td>
                      <div className="row-actions">
                        {resource === "patients" && (
                          <Link to={"/patients/" + row.id}>View</Link>
                        )}
                        {resource === "enquiries" && (
                          <Link to={"/enquiries/" + row.id}>View</Link>
                        )}
                        {canWrite && (
                          <button onClick={() => setEditing(row)}>Edit</button>
                        )}
                        {canWrite &&
                          resource === "enquiries" &&
                          ![
                            "CLOSED",
                            "CANCELLED",
                            "APPOINTMENT_SCHEDULED",
                          ].includes(row.status) && (
                            <button onClick={() => setConverting(row)}>
                              Convert
                            </button>
                          )}
                        {canWrite && resource === "appointments" && (
                          <>
                            <button
                              onClick={() => {
                                if (
                                  window.confirm(
                                    "Cancel this appointment? The record will remain in history.",
                                  )
                                )
                                  action(
                                    () =>
                                      api("/appointments/" + row.id, {
                                        method: "DELETE",
                                      }),
                                    "Appointment cancelled.",
                                  );
                              }}
                            >
                              Cancel
                            </button>
                            <button onClick={() => notify(row)}>Notify</button>
                            <button onClick={() => notify(row, true)}>
                              Test failure
                            </button>
                          </>
                        )}
                        {canWrite && resource === "follow-ups" && (
                          <>
                            <button
                              disabled={row.status === "COMPLETED"}
                              onClick={() =>
                                action(
                                  () =>
                                    api(
                                      "/follow-ups/" + row.id,
                                      send("PUT", {
                                        ...row,
                                        status: "COMPLETED",
                                      }),
                                    ),
                                  "Follow-up completed.",
                                )
                              }
                            >
                              Complete
                            </button>
                            <button onClick={() => notify(row)}>Remind</button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <div className="pagination">
          <span>
            {total} records · Page {page + 1} of{" "}
            {Math.max(1, Math.ceil(total / 15))}
          </span>
          <div>
            <button disabled={page === 0} onClick={() => setPage(page - 1)}>
              Previous
            </button>
            <button
              disabled={(page + 1) * 15 >= total}
              onClick={() => setPage(page + 1)}
            >
              Next
            </button>
          </div>
        </div>
      </section>
      {(editing || converting) && (
        <ResourceForm
          resource={converting ? "appointments" : resource}
          initial={
            converting
              ? {
                  id: 0,
                  patientId: converting.patientId,
                  departmentId: converting.departmentId,
                }
              : editing!
          }
          convertId={converting?.id}
          onClose={() => {
            setEditing(null);
            setConverting(null);
          }}
          onSaved={() => {
            setEditing(null);
            setConverting(null);
            setRevision((x) => x + 1);
            setMessage("Record saved successfully.");
          }}
        />
      )}
    </>
  );
}

type Field = {
  name: string;
  label?: string;
  type?: string;
  options?: string[];
  lookup?: string;
  required?: boolean;
  min?: number;
  max?: number;
};
const fields: Record<string, Field[]> = {
  patients: [
    { name: "fullName" },
    { name: "age", type: "number", min: 0, max: 120 },
    { name: "gender", options: ["UNDISCLOSED", "FEMALE", "MALE", "OTHER"] },
    { name: "phone" },
    { name: "email", type: "email" },
    { name: "city" },
    { name: "departmentId", lookup: "departments" },
    { name: "status", options: ["ACTIVE", "INACTIVE"] },
  ],
  enquiries: [
    { name: "patientId", lookup: "patients" },
    {
      name: "source",
      options: ["PHONE", "WEB", "WALK_IN", "EMAIL", "REFERRAL"],
    },
    { name: "reason" },
    { name: "departmentId", lookup: "departments" },
    { name: "assignedUserId", lookup: "staff" },
    { name: "priority", options: ["NORMAL", "LOW", "HIGH"] },
    { name: "status", options: definitions.enquiries.status },
    { name: "notes", required: false },
  ],
  appointments: [
    { name: "patientId", lookup: "patients" },
    { name: "doctorId", lookup: "doctors" },
    { name: "departmentId", lookup: "departments" },
    { name: "startsAt", type: "datetime-local" },
    { name: "type", options: ["INITIAL", "FOLLOW_UP"] },
    { name: "status", options: definitions.appointments.status },
    { name: "notes", required: false },
  ],
  "follow-ups": [
    { name: "patientId", lookup: "patients" },
    { name: "enquiryId", type: "number", required: false },
    { name: "appointmentId", type: "number", required: false },
    { name: "assignedUserId", lookup: "staff" },
    { name: "dueAt", type: "datetime-local" },
    {
      name: "communicationType",
      options: ["PHONE", "EMAIL", "IN_PERSON", "SMS"],
    },
    { name: "status", options: definitions["follow-ups"].status },
    { name: "notes", required: false },
  ],
  users: [
    { name: "fullName" },
    { name: "email", type: "email" },
    { name: "password", type: "password", required: false },
    {
      name: "role",
      options: ["RECEPTIONIST", "DOCTOR", "COORDINATOR", "MANAGER", "ADMIN"],
    },
    { name: "departmentId", lookup: "departments", required: false },
    { name: "active", options: ["true", "false"] },
  ],
};
export function ResourceForm({
  resource,
  initial,
  onClose,
  onSaved,
  convertId,
}: {
  resource: string;
  initial: Row;
  onClose: () => void;
  onSaved: () => void;
  convertId?: number;
}) {
  const [values, setValues] = useState<any>(() =>
      Object.fromEntries(
        fields[resource].map((f) => [
          f.name,
          initial[f.name] ?? f.options?.[0] ?? "",
        ]),
      ),
    ),
    [lookups, setLookups] = useState<Record<string, Row[]>>({}),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  useEffect(() => {
    let live = true;
    Promise.all(
      [
        ...new Set(
          fields[resource].filter((f) => f.lookup).map((f) => f.lookup!),
        ),
      ].map(async (key) => {
        let data = await api(
          "/" +
            key +
            (key === "staff" || key === "departments" ? "" : "?size=100"),
        );
        let rows = (data.content || data).map(flatten);
        if (data.totalPages > 1) {
          for (let page = 1; page < data.totalPages; page++) {
            const next = await api("/" + key + "?size=100&page=" + page);
            rows = rows.concat(next.content.map(flatten));
          }
        }
        return [key, rows];
      }),
    )
      .then((results) => {
        if (live) setLookups(Object.fromEntries(results));
      })
      .catch((e) => {
        if (live) setError(e.message);
      });
    return () => {
      live = false;
    };
  }, [resource]);
  useEffect(() => {
    const first = document.querySelector<HTMLButtonElement>(
      '[role="dialog"] .close',
    );
    first?.focus();
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
      if (e.key === "Tab") {
        const els = Array.from(
          document.querySelectorAll<HTMLElement>(
            '[role="dialog"] button:not(:disabled),[role="dialog"] input,[role="dialog"] select',
          ),
        );
        const first = els[0],
          last = els[els.length - 1];
        if (e.shiftKey && document.activeElement === first) {
          e.preventDefault();
          last.focus();
        } else if (!e.shiftKey && document.activeElement === last) {
          e.preventDefault();
          first.focus();
        }
      }
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [onClose]);
  async function submit(e: FormEvent) {
    e.preventDefault();
    const entered = new FormData(e.currentTarget as HTMLFormElement);
    const submitted = { ...values };
    for (const f of fields[resource]) {
      if (f.type === "datetime-local")
        submitted[f.name] = String(entered.get(f.name) || values[f.name]);
    }
    setError("");
    if (resource === "patients" && !/^FAKE-\d{6,12}$/.test(values.phone)) {
      setError("Phone must use FAKE- followed by 6 to 12 digits.");
      return;
    }
    if (resource === "patients" && !values.email.endsWith("@example.com")) {
      setError("Use a reserved example.com email address.");
      return;
    }
    if (
      resource === "follow-ups" &&
      !values.enquiryId &&
      !values.appointmentId
    ) {
      setError("Enter an enquiry or appointment ID.");
      return;
    }
    if (resource === "users" && !initial.id && !values.password) {
      setError("New users require a password of at least 12 characters.");
      return;
    }
    setBusy(true);
    try {
      const body = { ...submitted };
      for (const f of fields[resource]) {
        if (f.name.endsWith("Id") || f.type === "number")
          body[f.name] = body[f.name] === "" ? null : Number(body[f.name]);
        if (f.name === "active")
          body.active = body.active === "true" || body.active === true;
        if (f.type === "datetime-local" && body[f.name].length === 16)
          body[f.name] += ":00";
      }
      if (resource === "users" && !body.password) delete body.password;
      await api(
        convertId
          ? `/enquiries/${convertId}/convert-to-appointment`
          : "/" + resource + (initial.id ? "/" + initial.id : ""),
        send(initial.id ? "PUT" : "POST", body),
      );
      onSaved();
    } catch (e) {
      setError((e as Error).message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="modal-backdrop">
      <section
        role="dialog"
        aria-modal="true"
        aria-labelledby="form-title"
        className="modal"
      >
        <div className="panel-title">
          <h2 id="form-title">
            {convertId
              ? "Convert enquiry to appointment"
              : initial.id
                ? "Edit record"
                : "Add " + resource.replaceAll("-", " ")}
          </h2>
          <button className="close" aria-label="Close form" onClick={onClose}>
            <X />
          </button>
        </div>
        <p className="muted">
          Use fictional service information only. Times are in Asia/Kolkata.
        </p>
        {error && (
          <div role="alert" className="error">
            {error}
          </div>
        )}
        <form onSubmit={submit}>
          <div className="form-grid">
            {fields[resource].map((f) => (
              <label key={f.name}>
                {f.label || pretty(f.name)}
                {f.required === false ? " (optional)" : " *"}
                {f.options ? (
                  <select
                    value={String(values[f.name])}
                    onChange={(e) =>
                      setValues({ ...values, [f.name]: e.target.value })
                    }
                  >
                    {f.options.map((o) => (
                      <option key={o}>{o}</option>
                    ))}
                  </select>
                ) : f.lookup ? (
                  <select
                    required={f.required !== false}
                    value={values[f.name]}
                    onChange={(e) =>
                      setValues({ ...values, [f.name]: e.target.value })
                    }
                  >
                    <option value="">Select…</option>
                    {(lookups[f.lookup] || [])
                      .filter(
                        (r) =>
                          f.lookup !== "doctors" ||
                          !values.departmentId ||
                          r.departmentId === Number(values.departmentId),
                      )
                      .map((r) => (
                        <option key={r.id} value={r.id}>
                          {r.fullName || r.name || "#" + r.id}
                        </option>
                      ))}
                  </select>
                ) : (
                  <input
                    name={f.name}
                    type={f.type || "text"}
                    min={f.min}
                    max={f.max}
                    minLength={f.type === "password" ? 12 : undefined}
                    maxLength={
                      f.type === "password"
                        ? 72
                        : f.name === "notes"
                          ? 2000
                          : undefined
                    }
                    step={f.type === "datetime-local" ? 1800 : undefined}
                    required={f.required !== false}
                    value={values[f.name]}
                    onInput={(e) =>
                      setValues({ ...values, [f.name]: e.currentTarget.value })
                    }
                    onChange={(e) =>
                      setValues({ ...values, [f.name]: e.target.value })
                    }
                  />
                )}
              </label>
            ))}
          </div>
          <div className="form-actions">
            <button type="button" onClick={onClose}>
              Cancel
            </button>
            <button className="primary" disabled={busy}>
              {busy ? "Saving…" : "Save record"}
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}
function PatientDetails() {
  const { id } = useParams();
  const { user } = useContext(Auth);
  const [revision, setRevision] = useState(0);
  const [patient, setPatient] = useState<Row | null>(null),
    [history, setHistory] = useState<any>(null),
    [error, setError] = useState("");
  useEffect(() => {
    Promise.all([api("/patients/" + id), api("/patients/" + id + "/history")])
      .then(([p, h]) => {
        setPatient(flatten(p));
        setHistory(h);
      })
      .catch((e) => setError(e.message));
  }, [id, revision]);
  if (error)
    return (
      <div role="alert" className="error">
        {error}
      </div>
    );
  if (!patient)
    return (
      <div role="status" className="loading">
        Loading patient history…
      </div>
    );
  return (
    <>
      <Link className="back-link" to="/patients">
        ← Patient directory
      </Link>
      <div className="page-heading">
        <div>
          <p className="eyebrow">PATIENT #{id}</p>
          <h1>{patient.fullName}</h1>
          <p className="muted">
            {patient.email} · {patient.phone}
          </p>
        </div>
        <span className="status active">{patient.status}</span>
      </div>
      <section className="panel details">
        <h2>Service profile</h2>
        <dl>
          {["age", "gender", "city", "departmentId", "createdAt"].map((k) => (
            <div key={k}>
              <dt>{pretty(k)}</dt>
              <dd>{k.endsWith("At") ? date(patient[k]) : patient[k]}</dd>
            </div>
          ))}
        </dl>
      </section>
      {!["DOCTOR", "MANAGER"].includes(user?.role || "MANAGER") && (
        <CommunicationForm
          patientId={patient.id}
          onSaved={() => setRevision(revision + 1)}
        />
      )}{" "}
      {history &&
        Object.entries(history).map(([key, page]: any) => (
          <section className="panel details" key={key}>
            <h2>
              {pretty(key)} <small>({page.totalElements})</small>
            </h2>
            {page.content.length ? (
              <ul className="history">
                {page.content.map(flatten).map((r: Row) => (
                  <li key={r.id}>
                    <span>
                      #{r.id} · {r.status || r.type}
                    </span>
                    <p>{r.reason || r.notes}</p>
                    <small>{date(r.dueAt || r.startsAt || r.createdAt)}</small>
                  </li>
                ))}
              </ul>
            ) : (
              <p className="empty">No records yet.</p>
            )}
          </section>
        ))}
    </>
  );
}
