<template>
  <div class="dashboard">
    <h1>👤 Job Seeker Dashboard</h1>
    <p>Welcome! Browse jobs and manage your applications.</p>
    <button class="logout" @click="logout">Logout</button>

    <hr class="mt-16" />

    <!-- Alerts -->
    <p v-if="pageError" class="error">{{ pageError }}</p>
    <p v-if="pageMessage" class="success">{{ pageMessage }}</p>

    <!-- Tabs -->
    <div class="tabs">
      <button :class="{active: tab==='jobs'}" @click="tab='jobs'">Browse Jobs</button>
      <button :class="{active: tab==='apps'}" @click="tab='apps'">My Applications</button>
    </div>

    <!-- -------------------- Browse Jobs -------------------- -->
    <div v-if="tab==='jobs'">
      <div class="bar">
        <input v-model="filters.q" placeholder="Search (title/company/location)" />
        <select v-model="filters.jobType">
          <option value="">All Types</option>
          <option value="FULL_TIME">FULL_TIME</option>
          <option value="PART_TIME">PART_TIME</option>
        </select>
        <button @click="applyJobFilters">Filter</button>
        <button @click="resetJobFilters">Reset</button>
        <button @click="fetchJobs" :disabled="loadingJobs">{{ loadingJobs ? 'Loading...' : 'Refresh' }}</button>
      </div>

      <div class="card">
        <div class="card-header">
          <h3>Open Jobs</h3>
        </div>

        <table class="jobs-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Title</th>
              <th>Company</th>
              <th>Location</th>
              <th>Type</th>
              <th>Salary</th>
              <th class="actions">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="!loadingJobs && visibleJobs.length === 0">
              <td colspan="7" class="empty">No jobs to show.</td>
            </tr>
            <tr v-for="(job, idx) in visibleJobs" :key="job.id">
              <td>{{ idx + 1 }}</td>
              <td>{{ job.title }}</td>
              <td>{{ job.company }}</td>
              <td>{{ job.location }}</td>
              <td>{{ job.jobType }}</td>
              <td>{{ job.salary ?? '-' }}</td>
              <td class="actions">
                <button @click="openJobDetails(job)">Details</button>
                <button class="primary" @click="openApplyModal(job)">Apply</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- -------------------- My Applications -------------------- -->
    <div v-else>
      <div class="bar">
        <button @click="fetchMyApplications" :disabled="loadingApps">{{ loadingApps ? 'Loading...' : 'Refresh' }}</button>
      </div>

      <div class="card">
        <div class="card-header">
          <h3>My Applications</h3>
        </div>

        <table class="apps-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Job ID</th>
              <th>Resume URL</th>
              <th>Cover Letter</th>
              <th>Status</th>
              <th>Applied At</th>
              <th class="actions">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="!loadingApps && applications.length === 0">
              <td colspan="7" class="empty">You have not applied to any jobs yet.</td>
            </tr>
            <tr v-for="(a, i) in applications" :key="a.id">
              <td>{{ i + 1 }}</td>
              <td>{{ a.job?.id || a.jobId || '-' }}</td>
              <td><a :href="a.resumeUrl" target="_blank">{{ a.resumeUrl || '-' }}</a></td>
              <td class="wrap">{{ a.coverLetter || '-' }}</td>
              <td>{{ a.status }}</td>
              <td>{{ a.createdAt || '-' }}</td>
              <td class="actions">
                <button
                  class="danger"
                  :disabled="a.status === 'WITHDRAWN' || withdrawingId === a.id"
                  @click="withdraw(a.id)"
                >
                  {{ withdrawingId === a.id ? 'Withdrawing...' : (a.status === 'WITHDRAWN' ? 'Withdrawn' : 'Withdraw') }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Job Details Modal -->
    <div v-if="showDetails" class="modal-backdrop">
      <div class="modal">
        <h3>Job Details</h3>
        <div v-if="detailsJob">
          <p><strong>Title:</strong> {{ detailsJob.title }}</p>
          <p><strong>Company:</strong> {{ detailsJob.company }}</p>
          <p><strong>Location:</strong> {{ detailsJob.location }}</p>
          <p><strong>Type:</strong> {{ detailsJob.jobType }}</p>
          <p><strong>Salary:</strong> {{ detailsJob.salary ?? '-' }}</p>
          <p><strong>Description:</strong></p>
          <p class="wrap">{{ detailsJob.description }}</p>
        </div>
        <div class="actions">
          <button @click="closeJobDetails">Close</button>
        </div>
      </div>
    </div>

    <!-- Apply Modal -->
    <div v-if="showApply" class="modal-backdrop">
      <div class="modal">
        <h3>Apply to: {{ jobToApply?.title }}</h3>
        <p v-if="formError" class="error">{{ formError }}</p>

        <form @submit.prevent="submitApplication">
          <div class="row">
            <label>Resume URL (optional)</label>
            <input v-model.trim="applyForm.resumeUrl" placeholder="https://..." />
          </div>
          <div class="row">
            <label>Cover Letter (optional)</label>
            <textarea v-model.trim="applyForm.coverLetter" rows="4" placeholder="Write a brief note..."></textarea>
          </div>

          <div class="actions">
            <button type="button" @click="closeApplyModal">Cancel</button>
            <button type="submit" class="primary" :disabled="saving">
              {{ saving ? 'Submitting...' : 'Submit Application' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import API from "../api/api";

export default {
  name: "SeekerDashboard",
  data() {
    return {
      tab: "jobs",

      // jobs
      jobs: [],
      visibleJobs: [],
      loadingJobs: false,

      // filters
      filters: { q: "", jobType: "" },

      // applications
      applications: [],
      loadingApps: false,
      withdrawingId: null,

      // messages
      pageError: "",
      pageMessage: "",

      // job details
      showDetails: false,
      detailsJob: null,

      // apply modal
      showApply: false,
      jobToApply: null,
      applyForm: { resumeUrl: "", coverLetter: "" },
      formError: "",
      saving: false,
    };
  },
  created() {
    this.fetchJobs();
    this.fetchMyApplications();
  },
  methods: {
    logout() {
      localStorage.removeItem("token");
      localStorage.removeItem("role");
      this.$router.push("/login");
    },

    // --------------- JOBS ---------------
    async fetchJobs() {
      this.loadingJobs = true;
      this.pageError = "";
      try {
        const res = await API.get("/api/jobs"); // public: open jobs
        this.jobs = Array.isArray(res.data) ? res.data : [];
        this.applyJobFilters();
      } catch (err) {
        console.error(err);
        this.pageError = this.readError(err, "Failed to load jobs");
      } finally {
        this.loadingJobs = false;
      }
    },
    applyJobFilters() {
      const q = (this.filters.q || "").toLowerCase();
      const jt = this.filters.jobType || "";
      let list = [...this.jobs];

      if (jt) {
        list = list.filter((j) => j.jobType === jt);
      }
      if (q) {
        list = list.filter((j) => {
          const title = (j.title || "").toLowerCase();
          const comp = (j.company || "").toLowerCase();
          const loc = (j.location || "").toLowerCase();
          return title.includes(q) || comp.includes(q) || loc.includes(q);
        });
      }
      this.visibleJobs = list;
    },
    resetJobFilters() {
      this.filters.q = "";
      this.filters.jobType = "";
      this.applyJobFilters();
    },

    openJobDetails(job) {
      // Optionally fetch again by id if you want freshest data:
      // const res = await API.get(`/api/jobs/${job.id}`);
      this.detailsJob = job;
      this.showDetails = true;
    },
    closeJobDetails() {
      this.showDetails = false;
      this.detailsJob = null;
    },

    // --------------- APPLY ---------------
    openApplyModal(job) {
      this.jobToApply = job;
      this.applyForm = { resumeUrl: "", coverLetter: "" };
      this.formError = "";
      this.showApply = true;
    },
    closeApplyModal() {
      this.showApply = false;
      this.jobToApply = null;
      this.applyForm = { resumeUrl: "", coverLetter: "" };
    },
    async submitApplication() {
      if (!this.jobToApply?.id) {
        this.formError = "Invalid job selected.";
        return;
      }
      this.saving = true;
      this.formError = "";
      try {
        await API.post("/api/applications", {
          jobId: this.jobToApply.id,
          resumeUrl: this.applyForm.resumeUrl || null,
          coverLetter: this.applyForm.coverLetter || null,
        });
        this.pageMessage = "Application submitted successfully";
        this.closeApplyModal();
        // refresh my applications so user sees it immediately
        await this.fetchMyApplications();
      } catch (err) {
        console.error(err);
        // Show backend error like "You have already applied to this job" or "Job is closed"
        this.formError = this.readError(err, "Failed to submit application");
      } finally {
        this.saving = false;
      }
    },

    // --------------- MY APPLICATIONS ---------------
    async fetchMyApplications() {
      this.loadingApps = true;
      try {
        const res = await API.get("/api/applications/myApplications"); // seeker-only
        this.applications = Array.isArray(res.data) ? res.data : [];
      } catch (err) {
        console.error(err);
        this.pageError = this.readError(err, "Failed to load applications");
      } finally {
        this.loadingApps = false;
      }
    },
    async withdraw(applicationId) {
      if (!applicationId) return;
      this.withdrawingId = applicationId;
      try {
        const res = await API.post(`/api/applications/${applicationId}/withdraw`);
        // update local state
        const idx = this.applications.findIndex((a) => a.id === applicationId);
        if (idx !== -1) this.applications.splice(idx, 1, res.data);
        this.pageMessage = "Application withdrawn";
      } catch (err) {
        console.error(err);
        this.pageError = this.readError(err, "Failed to withdraw application");
      } finally {
        this.withdrawingId = null;
      }
    },

    // --------------- Helpers ---------------
    readError(err, fallback) {
      return (
        err?.response?.data?.error ||
        err?.response?.data?.message ||
        err?.message ||
        fallback
      );
    },
  },
};
</script>

<style scoped>
.dashboard { max-width: 1000px; margin: 24px auto; padding: 0 12px; }
.mt-16 { margin-top: 16px; }

.tabs { display: flex; gap: 8px; margin: 8px 0 16px; }
.tabs button { padding: 6px 10px; border: 1px solid #d1d5db; border-radius: 6px; background: #5e8fc0; cursor: pointer; }
.tabs button.active { background: #e5f6ff; border-color: #93c5fd; }

.bar { display: flex; gap: 8px; align-items: center; margin-bottom: 10px; }
.bar input, .bar select { padding: 6px 8px; }

.card { background: #f4f1f1; border: 1px solid #e5e7eb; border-radius: 8px; overflow: hidden; }
.card-header { display: flex; justify-content: space-between; align-items: center; padding: 10px 12px; border-bottom: 1px solid #e5e7eb; }

.jobs-table, .apps-table { width: 100%; border-collapse: collapse; }
.jobs-table th, .jobs-table td, .apps-table th, .apps-table td { border-bottom: 1px solid #eee; padding: 10px; text-align: left; vertical-align: top; }
.jobs-table th.actions, .jobs-table td.actions, .apps-table th.actions, .apps-table td.actions { white-space: nowrap; }

.empty { color: #6b7280; text-align: center; padding: 16px; }
.error { color: #dc2626; margin: 8px 0; }
.success { color: #16a34a; margin: 8px 0; }

button { padding: 6px 10px; border: 1px solid #d1d5db; border-radius: 6px; background: #5f93c6; cursor: pointer; }
button:hover { background: #f3f4f6; }
button.primary { border-color: #93c5fd; color: #1d4ed8; }
button.danger { border-color: #fca5a5; color: #b91c1c; }

button.logout {
  background: #ef4444;
  color: white;
  border-color: #dc2626;
}
button.logout:hover {
  background: #dc2626;
}

.modal-backdrop { position: fixed; inset: 0; background: rgba(0,0,0,0.35); display: flex; align-items: center; justify-content: center; padding: 12px; z-index: 50; }
.modal { width: 600px; max-width: 95vw; background: #fff; border-radius: 10px; padding: 16px; border: 1px solid #e5e7eb; }
.modal .row { display: flex; flex-direction: column; gap: 6px; margin-bottom: 10px; }
.modal .actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 12px; }
.wrap { white-space: pre-wrap; }
</style>
