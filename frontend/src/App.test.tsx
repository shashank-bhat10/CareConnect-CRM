import { render, screen, waitFor, fireEvent } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, it, expect, vi } from "vitest";
import { Login, Protected, Dashboard, ResourceForm, ResourcePage } from "./App";
import { api } from "./api";
vi.mock("./api", async (importOriginal) => ({
  ...(await importOriginal<typeof import("./api")>()),
  api: vi.fn(),
}));
const mocked = vi.mocked(api);
const wrap = (element: React.ReactNode) =>
  render(<MemoryRouter>{element}</MemoryRouter>);
beforeEach(() => {
  mocked.mockReset();
});
describe("Authentication", () => {
  it("labels the login form and submits credentials", async () => {
    mocked.mockResolvedValue({
      token: "test-token",
      user: { id: 1, fields: { role: "ADMIN" } },
    });
    wrap(<Login />);
    fireEvent.change(screen.getByLabelText("Email address"), {
      target: { value: "admin1@example.com" },
    });
    fireEvent.change(screen.getByLabelText("Password"), {
      target: { value: "SyntheticPassword!" },
    });
    fireEvent.click(
      screen.getByRole("button", { name: /Sign in to workspace/ }),
    );
    await waitFor(() =>
      expect(mocked).toHaveBeenCalledWith(
        "/auth/login",
        expect.objectContaining({ method: "POST" }),
      ),
    );
    expect(sessionStorage.getItem("token")).toBe("test-token");
  });
  it("shows a useful login error", async () => {
    mocked.mockRejectedValue(new Error("Invalid credentials"));
    wrap(<Login />);
    fireEvent.change(screen.getByLabelText("Email address"), {
      target: { value: "admin1@example.com" },
    });
    fireEvent.change(screen.getByLabelText("Password"), {
      target: { value: "incorrect" },
    });
    fireEvent.submit(
      screen
        .getByRole("button", { name: /Sign in to workspace/ })
        .closest("form")!,
    );
    expect(await screen.findByRole("alert")).toHaveTextContent(
      "Invalid credentials",
    );
  });
  it("hides protected content without a token", () => {
    wrap(
      <Protected>
        <h1>Private workspace</h1>
      </Protected>,
    );
    expect(screen.queryByText("Private workspace")).not.toBeInTheDocument();
  });
  it("shows protected content with a token", () => {
    sessionStorage.setItem("token", "test");
    wrap(
      <Protected>
        <h1>Private workspace</h1>
      </Protected>,
    );
    expect(screen.getByText("Private workspace")).toBeInTheDocument();
  });
});
describe("Dashboard", () => {
  it("shows loading state", () => {
    mocked.mockReturnValue(new Promise(() => {}));
    wrap(<Dashboard />);
    expect(screen.getByRole("status")).toHaveTextContent("Loading");
  });
  it("shows error and retry", async () => {
    mocked.mockRejectedValue(new Error("Service unavailable"));
    wrap(<Dashboard />);
    expect(await screen.findByRole("alert")).toHaveTextContent(
      "Service unavailable",
    );
    expect(
      screen.getByRole("button", { name: "Try again" }),
    ).toBeInTheDocument();
  });
  it("renders API counts", async () => {
    mocked.mockResolvedValue({
      activePatients: 135,
      newEnquiries: 30,
      scheduledAppointments: 72,
      overdueFollowUps: 70,
      completedAppointments: 36,
      missedAppointments: 36,
      enquiriesByDepartment: { Cardiology: 50 },
      appointmentStatuses: { COMPLETED: 36 },
      monthlyEnquiries: { "2026-12": 12 },
      recentActivity: [],
    });
    wrap(<Dashboard />);
    expect(await screen.findByText("135")).toBeInTheDocument();
    expect(screen.getByText("Workspace overview")).toBeInTheDocument();
  });
});
describe("Workflow forms", () => {
  const lookups = (path: string) =>
    Promise.resolve(
      path.startsWith("/staff")
        ? [{ id: 2, fullName: "Demo Staff" }]
        : path.startsWith("/departments")
          ? [{ id: 1, fields: { name: "General Medicine" } }]
          : {
              content: [
                {
                  id: 1,
                  fields: { fullName: "Synthetic Patient", departmentId: 1 },
                },
              ],
              totalPages: 1,
            },
    );
  it("validates fictional patient contact details", async () => {
    mocked.mockImplementation(lookups);
    wrap(
      <ResourceForm
        resource="patients"
        initial={{
          id: 0,
          fullName: "Synthetic Test",
          age: 20,
          gender: "UNDISCLOSED",
          phone: "12345678",
          email: "test@example.com",
          city: "Demo",
          departmentId: 1,
          status: "ACTIVE",
        }}
        onClose={() => {}}
        onSaved={() => {}}
      />,
    );
    fireEvent.submit(
      screen.getByRole("button", { name: "Save record" }).closest("form")!,
    );
    expect(await screen.findByRole("alert")).toHaveTextContent("FAKE-");
    expect(
      mocked.mock.calls.filter((c) => c[1]?.method === "POST"),
    ).toHaveLength(0);
  });
  it("submits enquiry status changes", async () => {
    mocked.mockImplementation(lookups);
    const saved = vi.fn();
    wrap(
      <ResourceForm
        resource="enquiries"
        initial={{
          id: 15,
          patientId: 1,
          source: "WEB",
          reason: "Service hours",
          departmentId: 1,
          assignedUserId: 2,
          priority: "NORMAL",
          status: "NEW",
          notes: "",
        }}
        onClose={() => {}}
        onSaved={saved}
      />,
    );
    fireEvent.change(screen.getByLabelText("Status *"), {
      target: { value: "CONTACTED" },
    });
    fireEvent.submit(
      screen.getByRole("button", { name: "Save record" }).closest("form")!,
    );
    await waitFor(() =>
      expect(mocked).toHaveBeenCalledWith(
        "/enquiries/15",
        expect.objectContaining({
          method: "PUT",
          body: expect.stringContaining("CONTACTED"),
        }),
      ),
    );
    await waitFor(() => expect(saved).toHaveBeenCalled());
  });
  it("creates appointments with numeric relationships", async () => {
    mocked.mockImplementation(lookups);
    wrap(
      <ResourceForm
        resource="appointments"
        initial={{
          id: 0,
          patientId: 1,
          doctorId: 1,
          departmentId: 1,
          startsAt: "2027-01-01T09:00",
          type: "INITIAL",
          status: "SCHEDULED",
        }}
        onClose={() => {}}
        onSaved={() => {}}
      />,
    );
    fireEvent.submit(
      screen.getByRole("button", { name: "Save record" }).closest("form")!,
    );
    await waitFor(() =>
      expect(mocked).toHaveBeenCalledWith(
        "/appointments",
        expect.objectContaining({
          method: "POST",
          body: expect.stringContaining("2027-01-01T09:00:00"),
        }),
      ),
    );
  });
  it("completes follow-ups through the edit form", async () => {
    mocked.mockImplementation(lookups);
    wrap(
      <ResourceForm
        resource="follow-ups"
        initial={{
          id: 22,
          patientId: 1,
          enquiryId: 1,
          assignedUserId: 2,
          dueAt: "2027-01-01T09:00",
          communicationType: "EMAIL",
          status: "PENDING",
        }}
        onClose={() => {}}
        onSaved={() => {}}
      />,
    );
    fireEvent.change(screen.getByLabelText("Status *"), {
      target: { value: "COMPLETED" },
    });
    fireEvent.submit(
      screen.getByRole("button", { name: "Save record" }).closest("form")!,
    );
    await waitFor(() =>
      expect(mocked).toHaveBeenCalledWith(
        "/follow-ups/22",
        expect.objectContaining({
          method: "PUT",
          body: expect.stringContaining("COMPLETED"),
        }),
      ),
    );
  });
  it("requires a follow-up parent", async () => {
    mocked.mockImplementation(lookups);
    wrap(
      <ResourceForm
        resource="follow-ups"
        initial={{
          id: 0,
          patientId: 1,
          assignedUserId: 2,
          dueAt: "2027-01-01T09:00",
          communicationType: "EMAIL",
          status: "PENDING",
        }}
        onClose={() => {}}
        onSaved={() => {}}
      />,
    );
    fireEvent.submit(
      screen.getByRole("button", { name: "Save record" }).closest("form")!,
    );
    expect(await screen.findByRole("alert")).toHaveTextContent(
      "enquiry or appointment",
    );
  });
  it("renders empty lists", async () => {
    mocked.mockImplementation((path) =>
      Promise.resolve(
        path === "/departments" ? [] : { content: [], totalElements: 0 },
      ),
    );
    wrap(<ResourcePage resource="patients" />);
    expect(await screen.findByText(/No matching records/)).toBeInTheDocument();
  });
});
