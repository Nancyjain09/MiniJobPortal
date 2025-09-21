<template>
  <div class="dashboard">
    <!-- ✅ Your existing header (unchanged) -->
    <h1>📚 JOB ADMINISTRATOR Dashboard</h1>
    <p>Welcome ADMINISTRATOR! You can manage JOBS here.</p>
    <button @click="logout">Logout</button>

    <!-- Divider -->
    <hr class="mt-16" />

    <!-- Alerts -->
    <p v-if="pageError" class="error">{{ pageError }}</p>
    <p v-if="pageMessage" class="success">{{ pageMessage }}</p>

    <!-- Top bar -->
    <div class="bar">
      <div class="left">
        <button @click="openAddModal">+ Add Job</button>
      </div>
      <div class="right">
        <!-- Simple client-side filters (optional) -->
        <input v-model="filters.q" placeholder="Search (title/company/location)" />
        <select v-model="filters.jobType">
          <option value="">All Types</option>
          <option value="FULL_TIME">FULL_TIME</option>
          <option value="PART_TIME">PART_TIME</option>
        </select>
        <button @click="applyClientFilters">Filter</button>
        <button @click="resetFilters">Reset</button>
      </div>
    </div>

    <!-- Jobs table -->
    <div class="card">
      <div class="card-header">
        <h3>Jobs (OPEN only list)</h3>
        <button @click="fetchJobs" :disabled="loading">{{ loading ? 'Loading...' : 'Refresh' }}</button>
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
            <th>Status</th>
            <th class="actions">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="!loading && visibleJobs.length === 0">
            <td colspan="8" class="empty">No jobs to show.</td>
          </tr>
          <tr v-for="(job, idx) in visibleJobs" :key="job.id">
            <td>{{ idx + 1 }}</td>
            <td>{{ job.title }}</td>
            <td>{{ job.company }}</td>
            <td>{{ job.location }}</td>
            <td>{{ job.jobType }}</td>
            <td>{{ job.salary ?? '-' }}</td>
            <td>{{ job.status }}</td>
            <td class="actions">
              <button @click="openEditModal(job)">Edit</button>
              <button class="danger" @click="openCloseConfirm(job)">Close</button>
              <button @click="openAppsPanel(job)">Applications</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Add Job Modal -->
    <div v-if="showAdd" class="modal-backdrop">
      <div class="modal">
        <h3>Add Job</h3>
        <p v-if="formError" class="error">{{ formError }}</p>

        <form @submit.prevent="submitAddJob">
          <div class="row">
            <label>Title *</label>
            <input v-model.trim="newJob.title" required />
          </div>
          <div class="row">
            <label>Company *</label>
            <input v-model.trim="newJob.company" required />
          </div>
          <div class="row">
            <label>Location *</label>
            <input v-model.trim="newJob.location" required />
          </div>
          <div class="row">
            <label>Job Type *</label>
            <select v-model="newJob.jobType" required>
              <option value="">Select</option>
              <option value="FULL_TIME">FULL_TIME</option>
              <option value="PART_TIME">PART_TIME</option>
            </select>
          </div>
          <div class="row">
            <label>Salary</label>
            <input v-model.number="newJob.salary" type="number" step="0.01" placeholder="e.g., 75000.5" />
          </div>
          <div class="row">
            <label>Description *</label>
            <textarea v-model.trim="newJob.description" rows="4" required />
          </div>

          <div class="actions">
            <button type="button" @click="closeAddModal">Cancel</button>
            <button type="submit" :disabled="saving">
              {{ saving ? 'Saving...' : 'Create' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Edit Job Modal -->
    <div v-if="showEdit" class="modal-backdrop">
      <div class="modal">
        <h3>Edit Job</h3>
        <p v-if="formError" class="error">{{ formError }}</p>

        <form @submit.prevent="submitEditJob">
          <div class="row">
            <label>Title</label>
            <input v-model.trim="editJob.title" />
          </div>
          <div class="row">
            <label>Company</label>
            <input v-model.trim="editJob.company" />
          </div>
          <div class="row">
            <label>Location</label>
            <input v-model.trim="editJob.location" />
          </div>
          <div class="row">
            <label>Job Type</label>
            <select v-model="editJob.jobType">
              <option value="">(no change)</option>
              <option value="FULL_TIME">FULL_TIME</option>
              <option value="PART_TIME">PART_TIME</option>
            </select>
          </div>
          <div class="row">
            <label>Salary</label>
            <input v-model.number="editJob.salary" type="number" step="0.01" />
          </div>
          <div class="row">
            <label>Description</label>
            <textarea v-model.trim="editJob.description" rows="4" />
          </div>

          <div class="actions">
            <button type="button" @click="closeEditModal">Cancel</button>
            <button type="submit" :disabled="saving">
              {{ saving ? 'Updating...' : 'Update' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Close Confirmation -->
    <div v-if="showClose" class="modal-backdrop">
      <div class="modal">
        <h3>Close Job</h3>
        <p>Are you sure you want to close <strong>{{ jobToClose?.title }}</strong>?</p>
        <div class="actions">
          <button @click="cancelClose">Cancel</button>
          <button class="danger" @click="confirmClose" :disabled="saving">
            {{ saving ? 'Closing...' : 'Yes, Close' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Applications Drawer/Panel -->
    <div v-if="showApps" class="drawer">
      <div class="drawer-header">
        <h3>Applications for: {{ appsForJob?.title }}</h3>
        <button @click="closeAppsPanel">✕</button>
      </div>
      <div class="drawer-body">
        <p v-if="appsLoading">Loading applications...</p>
        <p v-if="appsError" class="error">{{ appsError }}</p>
        <table v-if="!appsLoading && applications.length" class="apps-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Resume URL</th>
              <th>Cover Letter</th>
              <th>Status</th>
              <th>Applied At</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(a, i) in applications" :key="a.id">
              <td>{{ i + 1 }}</td>
              <td><a :href="a.resumeUrl" target="_blank">{{ a.resumeUrl || '-' }}</a></td>
              <td class="wrap">{{ a.coverLetter || '-' }}</td>
              <td>{{ a.status }}</td>
              <td>{{ a.createdAt || '-' }}</td>
            </tr>
          </tbody>
        </table>
        <p v-if="!appsLoading && !applications.length" class="empty">No applications yet.</p>
      </div>
    </div>
  </div>
</template>

<script>
import API from "../api/api"; // your axios with token interceptor

export default {
  name: "AdminDashboard",
  data() {
    return {
      // jobs
      jobs: [],
      visibleJobs: [],
      loading: false,
      pageError: "",
      pageMessage: "",

      // filters (simple client-side)
      filters: { q: "", jobType: "" },

      // add modal
      showAdd: false,
      newJob: {
        title: "",
        company: "",
        location: "",
        jobType: "",
        salary: null,
        description: "",
      },

      // edit modal
      showEdit: false,
      editJob: {
        id: null,
        title: "",
        company: "",
        location: "",
        jobType: "",
        salary: null,
        description: "",
      },

      // close confirm
      showClose: false,
      jobToClose: null,

      // apps drawer
      showApps: false,
      appsForJob: null,
      applications: [],
      appsLoading: false,
      appsError: "",

      // shared flags
      saving: false,
      formError: "",
    };
  },
  created() {
    this.fetchJobs();
  },
  methods: {
    // ✅ keep your existing method unchanged
    logout() {
      localStorage.removeItem("token");
      localStorage.removeItem("role");
      this.$router.push("/login");
    },

    // ---------------- Fetch & Filter ----------------
    async fetchJobs() {
      this.loading = true;
      this.pageError = "";
      try {
        const res = await API.get("/api/jobs"); // public endpoint (OPEN jobs)
        this.jobs = Array.isArray(res.data) ? res.data : [];
        this.applyClientFilters();
      } catch (err) {
        console.error(err);
        this.pageError = this.readError(err, "Failed to load jobs");
      } finally {
        this.loading = false;
      }
    },
    applyClientFilters() {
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
    resetFilters() {
      this.filters.q = "";
      this.filters.jobType = "";
      this.applyClientFilters();
    },

    // ---------------- Add Job ----------------
    openAddModal() {
      this.formError = "";
      this.newJob = {
        title: "",
        company: "",
        location: "",
        jobType: "",
        salary: null,
        description: "",
      };
      this.showAdd = true;
    },
    closeAddModal() {
      this.showAdd = false;
    },
    async submitAddJob() {
      // Frontend validations (keep simple but helpful)
      if (!this.newJob.title?.trim()) return (this.formError = "Title is required");
      if (!this.newJob.company?.trim()) return (this.formError = "Company is required");
      if (!this.newJob.location?.trim()) return (this.formError = "Location is required");
      if (!this.newJob.jobType) return (this.formError = "Job type is required (FULL_TIME or PART_TIME)");
      if (!this.newJob.description?.trim()) return (this.formError = "Description is required");

      this.saving = true;
      this.formError = "";
      try {
        const res = await API.post("/api/jobs", this.newJob); // ADMIN only
        this.pageMessage = "Job created successfully";
        // add to local list (OPEN list)
        this.jobs.unshift(res.data);
        this.applyClientFilters();
        this.closeAddModal();
      } catch (err) {
        console.error(err);
        this.formError = this.readError(err, "Failed to create job");
      } finally {
        this.saving = false;
      }
    },

    // ---------------- Edit Job ----------------
    openEditModal(job) {
      this.formError = "";
      this.editJob = {
        id: job.id,
        title: job.title || "",
        company: job.company || "",
        location: job.location || "",
        jobType: job.jobType || "",
        salary: job.salary ?? null,
        description: job.description || "",
      };
      this.showEdit = true;
    },
    closeEditModal() {
      this.showEdit = false;
    },
    async submitEditJob() {
      if (!this.editJob.id) return (this.formError = "Invalid job selection");

      this.saving = true;
      this.formError = "";
      try {
        const payload = {
          // send only fields that may be updated (simple approach)
          title: this.editJob.title || undefined,
          company: this.editJob.company || undefined,
          location: this.editJob.location || undefined,
          jobType: this.editJob.jobType || undefined,
          salary: this.editJob.salary ?? undefined,
          description: this.editJob.description || undefined,
        };
        const res = await API.put(`/api/jobs/${this.editJob.id}`, payload); // ADMIN only
        // update local list
        const idx = this.jobs.findIndex((j) => j.id === this.editJob.id);
        if (idx !== -1) this.jobs.splice(idx, 1, res.data);
        this.applyClientFilters();
        this.pageMessage = "Job updated successfully";
        this.closeEditModal();
      } catch (err) {
        console.error(err);
        this.formError = this.readError(err, "Failed to update job");
      } finally {
        this.saving = false;
      }
    },

    // ---------------- Close Job ----------------
    openCloseConfirm(job) {
      this.jobToClose = job;
      this.showClose = true;
    },
    cancelClose() {
      this.showClose = false;
      this.jobToClose = null;
    },
    async confirmClose() {
      if (!this.jobToClose?.id) return;
      this.saving = true;
      try {
        await API.delete(`/api/jobs/${this.jobToClose.id}`); // ADMIN only
        // mark as closed locally (and remove from OPEN list)
        const idx = this.jobs.findIndex((j) => j.id === this.jobToClose.id);
        if (idx !== -1) {
          this.jobs[idx].status = "CLOSED";
          // remove from OPEN table view
          this.jobs.splice(idx, 1);
        }
        this.applyClientFilters();
        this.pageMessage = "Job closed successfully";
        this.cancelClose();
      } catch (err) {
        console.error(err);
        this.pageError = this.readError(err, "Failed to close job");
      } finally {
        this.saving = false;
      }
    },

    // ---------------- Applications Drawer ----------------
    openAppsPanel(job) {
      this.appsForJob = job;
      this.showApps = true;
      this.loadApplications(job.id);
    },
    closeAppsPanel() {
      this.showApps = false;
      this.appsForJob = null;
      this.applications = [];
      this.appsError = "";
    },
    async loadApplications(jobId) {
      this.appsLoading = true;
      this.appsError = "";
      try {
        const res = await API.get(`/api/applications/job/${jobId}`); // ADMIN only
        this.applications = Array.isArray(res.data) ? res.data : [];
      } catch (err) {
        console.error(err);
        this.appsError = this.readError(err, "Failed to load applications");
      } finally {
        this.appsLoading = false;
      }
    },

    // ---------------- Helpers ----------------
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
.bar { display: flex; justify-content: space-between; align-items: center; gap: 12px; margin: 12px 0; }
.bar input, .bar select { padding: 6px 8px; }
.card { background: #fff; border: 1px solid #e5e7eb; border-radius: 8px; overflow: hidden; margin-top: 8px; }
.card-header { display: flex; justify-content: space-between; align-items: center; padding: 10px 12px; border-bottom: 1px solid #e5e7eb; }
.jobs-table, .apps-table { width: 100%; border-collapse: collapse; }
.jobs-table th, .jobs-table td, .apps-table th, .apps-table td { border-bottom: 1px solid #eee; padding: 10px; text-align: left; vertical-align: top; }
.jobs-table th.actions, .jobs-table td.actions { white-space: nowrap; }
.empty { color: #6b7280; text-align: center; padding: 16px; }
.error { color: #dc2626; margin: 8px 0; }
.success { color: #16a34a; margin: 8px 0; }
button { padding: 6px 10px; border: 1px solid #d1d5db; border-radius: 6px; background: #739ec9; cursor: pointer; }
button:hover { background: #f3f4f6; }
button.danger { border-color: #fca5a5; color: #b91c1c; }
.modal-backdrop { position: fixed; inset: 0; background: rgba(0,0,0,0.35); display: flex; align-items: center; justify-content: center; padding: 12px; z-index: 50; }
.modal { width: 600px; max-width: 95vw; background: #fff; border-radius: 10px; padding: 16px; border: 1px solid #e5e7eb; }
.modal .row { display: flex; flex-direction: column; gap: 6px; margin-bottom: 10px; }
.modal .actions { display: flex; justify-content: flex-end; gap: 8px; margin-top: 12px; }
.drawer { position: fixed; top: 0; right: 0; width: 520px; max-width: 95vw; height: 100vh; background: #fff; border-left: 1px solid #e5e7eb; box-shadow: -4px 0 12px rgba(0,0,0,0.05); z-index: 40; display: flex; flex-direction: column; }
.drawer-header { display: flex; justify-content: space-between; align-items: center; padding: 12px; border-bottom: 1px solid #e5e7eb; }
.drawer-body { padding: 12px; overflow: auto; }
.wrap { white-space: pre-wrap; }
</style>
