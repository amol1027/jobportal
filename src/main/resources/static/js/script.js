const JobPortal = (() => {
    const api = async (url, options = {}) => {
        const config = {
            credentials: "same-origin",
            headers: options.body instanceof FormData ? {} : { "Content-Type": "application/json" },
            ...options
        };
        const response = await fetch(url, config);
        const text = await response.text();
        let data = null;
        if (text) {
            try {
                data = JSON.parse(text);
            } catch {
                data = { message: text };
            }
        }
        if (!response.ok) {
            throw new Error(data?.message || "Request failed");
        }
        return data;
    };

    const page = () => window.location.pathname.replace(/\\/g, "/");
    const qs = (selector, root = document) => root.querySelector(selector);
    const qsa = (selector, root = document) => [...root.querySelectorAll(selector)];

    const toast = (message, type = "success") => {
        let box = qs("#app-alert");
        if (!box) {
            box = document.createElement("div");
            box.id = "app-alert";
            box.className = "position-fixed top-0 start-50 translate-middle-x p-3";
            box.style.zIndex = "3000";
            document.body.appendChild(box);
        }
        box.innerHTML = `<div class="alert alert-${type} shadow mb-0">${message}</div>`;
        setTimeout(() => (box.innerHTML = ""), 3600);
    };

    window.addEventListener("unhandledrejection", (event) => {
        toast(event.reason?.message || "Something went wrong", "danger");
    });

    const roleForPath = () => {
        const path = page();
        if (path.includes("/provider/")) return "JOB_PROVIDER";
        if (path.includes("/expert/")) return "SUBJECT_EXPERT";
        return "JOB_SEEKER";
    };

    const loginPageForRole = (role = roleForPath()) => {
        if (role === "JOB_PROVIDER") return "/provider/provider_login.html";
        if (role === "SUBJECT_EXPERT") return "/expert/expert_login.html";
        return "/jobseeker/jobseeker_login.html";
    };

    const requireRole = async (role) => {
        try {
            const user = await api("/api/auth/me");
            if (user.role !== role) {
                window.location.href = loginPageForRole(role);
            }
            qsa(".dashboard-title").forEach((title) => {
                title.textContent = title.textContent.replace(/Welcome.*/, `Welcome ${user.name}`);
            });
            return user;
        } catch {
            window.location.href = loginPageForRole(role);
            return null;
        }
    };

    const wireLogout = () => {
        qsa(".btn-logout").forEach((button) => {
            button.addEventListener("click", async (event) => {
                event.preventDefault();
                await api("/api/auth/logout", { method: "POST" });
                window.location.href = button.getAttribute("href") || "/";
            });
        });
    };

    const wireRegister = () => {
        const form = qs("form");
        if (!form || !page().includes("register")) return;
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            const name = qs("input[name='name'], input[placeholder*='Name']", form);
            const email = qs("input[type='email']", form);
            const passwords = qsa("input[type='password']", form);
            const password = passwords[0];
            const confirmPassword = passwords[1];
            if (confirmPassword && password.value !== confirmPassword.value) {
                toast("Passwords do not match", "danger");
                return;
            }
            await api("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({
                    name: name.value.trim(),
                    email: email.value.trim(),
                    password: password.value,
                    role: roleForPath(),
                    phone: qsa("input[type='tel']", form)[0]?.value || null
                })
            });
            toast("Registration successful. Please login.");
            setTimeout(() => {
                window.location.href = loginPageForRole(roleForPath());
            }, 900);
        });
    };

    const wireLogin = () => {
        const form = qs("form");
        if (!form || !page().includes("login")) return;
        const submit = qs("button[type='submit'], .btn-login, .btn-primary", form);
        let loggingIn = false;
        const doLogin = async (event) => {
            event.preventDefault();
            if (loggingIn) return;
            loggingIn = true;
            const email = qs("input[type='email']", form).value.trim();
            const password = qs("input[type='password']", form).value;
            try {
                const user = await api("/api/auth/login", {
                    method: "POST",
                    body: JSON.stringify({ email, password, role: roleForPath() })
                });
                toast(`Welcome, ${user.name}`);
                setTimeout(() => (window.location.href = "dashboard.html"), 600);
            } finally {
                loggingIn = false;
            }
        };
        form.addEventListener("submit", doLogin);
        if (submit) submit.addEventListener("click", doLogin);
    };

    const wireAddJob = () => {
        const form = qs("form");
        if (!form || !page().includes("/provider/add_job")) return;
        const jobId = new URLSearchParams(window.location.search).get("jobId");
        if (jobId) {
            requireRole("JOB_PROVIDER").then(async (user) => {
                if (!user) return;
                const job = await api(`/api/jobs/${jobId}`);
                qs(".page-title").textContent = "Edit Job";
                qs(".btn-submit").innerHTML = `<i class="fa-solid fa-floppy-disk me-2"></i> Save Changes`;
                qs("#companyName").value = job.companyName;
                qs("#jobRole").value = job.jobTitle;
                qs("#salary").value = job.salary;
                qs("#location").value = job.location;
                qs("#skills").value = job.skills;
                qs("#eligibility").value = job.eligibility;
                qs("#jobDescription").value = job.description;
                qs("#lastDate").value = job.deadline;
            });
        }
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            await requireRole("JOB_PROVIDER");
            await api(jobId ? `/api/jobs/${jobId}` : "/api/jobs", {
                method: jobId ? "PUT" : "POST",
                body: JSON.stringify({
                    companyName: qs("#companyName").value.trim(),
                    jobTitle: qs("#jobRole").value.trim(),
                    salary: qs("#salary").value.trim() || "Not disclosed",
                    location: qs("#location").value.trim(),
                    skills: qs("#skills")?.value.trim() || qs("#eligibility").value.trim(),
                    eligibility: qs("#eligibility").value.trim(),
                    description: qs("#jobDescription").value.trim(),
                    deadline: qs("#lastDate").value
                })
            });
            toast(jobId ? "Job updated successfully" : "Job posted successfully");
            if (jobId) {
                setTimeout(() => (window.location.href = "manage_jobs.html"), 700);
            } else {
                form.reset();
            }
        });
    };

    const jobCard = (job, applied = false) => `
        <div class="col-12 col-md-6 col-lg-4">
            <div class="job-card">
                <div class="d-flex justify-content-between align-items-start">
                    <div class="company-logo logo-microsoft"><i class="fa-solid fa-building"></i></div>
                    <span class="badge bg-primary rounded-pill px-3 py-2 fw-medium">${job.deadline}</span>
                </div>
                <h3 class="job-title">${job.jobTitle}</h3>
                <div class="company-name">${job.companyName}</div>
                <div class="job-meta">
                    <span><i class="fa-solid fa-location-dot text-danger"></i> ${job.location}</span>
                    <span><i class="fa-solid fa-money-bill-wave text-success"></i> ${job.salary}</span>
                </div>
                <p class="job-desc">${job.description}</p>
                <p class="small text-muted mb-3"><strong>Skills:</strong> ${job.skills}</p>
                <a href="apply_job.html?jobId=${job.id}" class="btn ${applied ? "btn-success disabled" : "btn-outline-primary"} btn-apply mt-auto">
                    ${applied ? "Applied" : "Apply Now"}
                </a>
            </div>
        </div>`;

    const loadJobs = async () => {
        if (!page().includes("/jobseeker/view_jobs")) return;
        await requireRole("JOB_SEEKER");
        const jobs = await api("/api/jobs");
        const apps = await api("/api/applications/me");
        const appliedIds = new Set(apps.map((item) => item.jobId));
        const grid = qs(".container.mb-5 .row.g-4");
        if (!grid) return;

        const renderJobs = (items) => {
            grid.innerHTML = items.length
                ? items.map((job) => jobCard(job, appliedIds.has(job.id))).join("")
                : `<div class="col-12"><div class="alert alert-info">No jobs match your search criteria.</div></div>`;
        };

        renderJobs(jobs);

        const searchInput = qs(".search-input");
        const searchBtn = qs(".btn-search");
        const searchForm = qs(".search-section form");
        
        const applyFilter = () => {
            const term = searchInput?.value.trim().toLowerCase() || "";
            renderJobs(jobs.filter((job) => [job.companyName, job.jobTitle, job.location, job.skills, job.description]
                .some((value) => value?.toLowerCase().includes(term))));
        };

        if (searchForm && !searchForm.dataset.bound) {
            searchForm.dataset.bound = "true";
            searchForm.addEventListener("submit", (e) => { e.preventDefault(); applyFilter(); });
            searchInput?.addEventListener("input", applyFilter);
            searchBtn?.addEventListener("click", applyFilter);
        }
    };

    const wireApplyJob = () => {
        const form = qs("form");
        if (!form || !page().includes("/jobseeker/apply_job")) return;
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            await requireRole("JOB_SEEKER");
            const jobId = new URLSearchParams(window.location.search).get("jobId");
            const file = qs("#resumeUpload")?.files?.[0];
            if (file) {
                const data = new FormData();
                data.append("file", file);
                await api("/api/resumes/upload", { method: "POST", body: data });
            }
            if (jobId) {
                await api(`/api/applications/apply/${jobId}`, { method: "POST" });
            }
            toast("Application submitted successfully");
            form.reset();
        });
    };

    const wireResumeUpload = () => {
        const form = qs("form");
        if (!form || !page().includes("/jobseeker/upload_resume")) return;
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            await requireRole("JOB_SEEKER");
            const file = qs("#resumeFile").files[0];
            const data = new FormData();
            data.append("file", file);
            await api("/api/resumes/upload", { method: "POST", body: data });
            toast("Resume uploaded successfully");
            form.reset();
        });
    };

    const loadProviderJobs = async () => {
        if (!page().includes("/provider/manage_jobs")) return;
        await requireRole("JOB_PROVIDER");
        const jobs = await api("/api/jobs/provider/mine");
        const tbody = qs("tbody");
        if (!tbody) return;
        const renderJobs = (items) => {
            tbody.innerHTML = items.length
                ? items.map((job) => `
                <tr>
                    <td class="company-name">${job.companyName}</td>
                    <td class="job-role">${job.jobTitle}</td>
                    <td><i class="fa-solid fa-location-dot text-muted me-1"></i>${job.location}</td>
                    <td>${job.salary}</td>
                    <td>
                        <div class="action-flex">
                            <a class="btn btn-action btn-edit" href="add_job.html?jobId=${job.id}">
                                <i class="fa-solid fa-pen-to-square"></i> Edit
                            </a>
                            <button class="btn btn-action btn-delete" data-delete-job="${job.id}">
                                <i class="fa-solid fa-trash"></i> Delete
                            </button>
                        </div>
                    </td>
                </tr>`).join("")
                : `<tr><td colspan="5" class="text-center text-muted py-4">No jobs posted yet.</td></tr>`;
            qsa("[data-delete-job]").forEach((button) => {
                button.addEventListener("click", async () => {
                    await api(`/api/jobs/${button.dataset.deleteJob}`, { method: "DELETE" });
                    toast("Job deleted");
                    loadProviderJobs();
                });
            });
        };
        renderJobs(jobs);
        const searchForm = qs(".search-section form");
        const searchInput = qs(".search-input");
        const applyFilter = () => {
            const term = searchInput?.value.trim().toLowerCase() || "";
            renderJobs(jobs.filter((job) => [job.companyName, job.jobTitle, job.location, job.skills]
                .some((value) => value?.toLowerCase().includes(term))));
        };
        if (searchForm && !searchForm.dataset.bound) {
            searchForm.dataset.bound = "true";
            searchForm.addEventListener("submit", (event) => {
                event.preventDefault();
                applyFilter();
            });
            searchInput?.addEventListener("input", applyFilter);
        }
    };

    const loadApplicants = async () => {
        if (!page().includes("/provider/applicants")) return;
        await requireRole("JOB_PROVIDER");
        const applicants = await api("/api/applications/provider");
        const target = qs("#applicants-list");
        target.innerHTML = applicants.length
            ? applicants.map((app) => `
                <tr>
                    <td>${app.applicantName}<br><span class="text-muted small">${app.applicantEmail}</span></td>
                    <td>${app.jobTitle}</td>
                    <td>${app.companyName}</td>
                    <td>${app.resumeFilePath ? `<a href="${app.resumeFilePath}" target="_blank">${app.resumeFileName}</a>` : `<span class="text-muted">No resume</span>`}</td>
                    <td>${new Date(app.appliedAt).toLocaleString()}</td>
                    <td>
                        <select class="form-select form-select-sm" data-status="${app.id}">
                            ${["APPLIED", "REVIEWED", "SHORTLISTED", "REJECTED"].map((status) =>
                                `<option value="${status}" ${status === app.status ? "selected" : ""}>${status}</option>`).join("")}
                        </select>
                    </td>
                    <td>
                        <button class="btn btn-sm btn-outline-success" data-save-status="${app.id}">Save</button>
                    </td>
                </tr>`).join("")
            : `<tr><td colspan="7" class="text-center text-muted py-4">No applications yet.</td></tr>`;
        qsa("[data-save-status]").forEach((button) => {
            button.addEventListener("click", async () => {
                const status = qs(`[data-status="${button.dataset.saveStatus}"]`).value;
                await api(`/api/applications/${button.dataset.saveStatus}/status`, {
                    method: "PUT",
                    body: JSON.stringify({ status })
                });
                toast("Application status updated");
                loadApplicants();
            });
        });
    };

    const wireQuestionForm = () => {
        const form = qs("form");
        if (!form || !page().includes("/expert/add_questions")) return;
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            await requireRole("SUBJECT_EXPERT");
            const options = qsa(".options-wrapper input[type='text']");
            await api("/api/mock-questions", {
                method: "POST",
                body: JSON.stringify({
                    subject: qs("#subjectSelect").value,
                    question: qs("#questionBody").value.trim(),
                    optionA: options[0].value.trim(),
                    optionB: options[1].value.trim(),
                    optionC: options[2].value.trim(),
                    optionD: options[3].value.trim(),
                    correctAnswer: qs("#correctAnswer").value
                })
            });
            toast("Question added successfully");
            form.reset();
        });
    };

    const wireResourceForm = () => {
        const form = qs("form");
        if (!form || !(page().includes("/expert/upload_material") || page().includes("/expert/upload_resources"))) return;
        form.addEventListener("submit", async (event) => {
            event.preventDefault();
            await requireRole("SUBJECT_EXPERT");
            const subject = qs("#materialSubject")?.value || "Interview Preparation";
            const videoLink = qs("#videoLink")?.value.trim();
            const pdf = qs("#pdfDocument")?.files?.[0];
            if (videoLink) {
                await api("/api/interview-resources", {
                    method: "POST",
                    body: JSON.stringify({ title: `${subject} Video`, type: "YOUTUBE", link: videoLink })
                });
            }
            if (pdf) {
                const data = new FormData();
                data.append("title", `${subject} PDF`);
                data.append("file", pdf);
                await api("/api/interview-resources/upload", { method: "POST", body: data });
            }
            if (!videoLink && !pdf) {
                toast("Add a YouTube link or PDF file", "danger");
                return;
            }
            toast("Resource saved successfully");
            form.reset();
        });
    };

    const loadMockTest = async () => {
        if (!page().includes("/jobseeker/mock_test")) return;
        await requireRole("JOB_SEEKER");
        const allQuestions = await api("/api/mock-questions");
        const form = qs(".test-container form");
        const result = qs(".result-area");
        
        const renderTest = (questions) => {
            if (result) result.style.display = "none";
            if (!form) return;
            if (!questions.length) {
                form.innerHTML = `<div class="alert alert-info">No mock questions found.</div>`;
                return;
            }
            form.innerHTML = questions.slice(0, 10).map((question, index) => `
                <div class="question-box" data-answer="${question.correctAnswer}">
                    <h4 class="question-title">${index + 1}. <span class="badge bg-secondary me-2">${question.subject || 'General'}</span> ${question.question}</h4>
                    ${["A", "B", "C", "D"].map((option) => `
                        <label class="option-wrapper">
                            <input type="radio" name="q${question.id}" value="${option}">
                            <span class="custom-radio"></span>
                            <span class="option-text">${question[`option${option}`]}</span>
                        </label>`).join("")}
                </div>`).join("") + `
                <div class="submit-section">
                    <button type="button" class="btn btn-submit-test">
                        <i class="fa-solid fa-flag-checkered me-2"></i> Submit Test
                    </button>
                </div>`;
            
            qs(".btn-submit-test", form).addEventListener("click", () => {
                const boxes = qsa(".question-box", form);
                const score = boxes.filter((box) => qs("input:checked", box)?.value === box.dataset.answer).length;
                if (result) {
                    result.style.display = "block";
                    qs(".result-score", result).textContent = `${score} / ${boxes.length}`;
                } else {
                    toast(`You scored ${score} out of ${boxes.length}`, "info");
                }
            });
        };

        renderTest(allQuestions);

        const filterInput = qs("#subjectFilter");
        if (filterInput && !filterInput.dataset.bound) {
            filterInput.dataset.bound = "true";
            filterInput.addEventListener("input", (e) => {
                const term = e.target.value.trim().toLowerCase();
                const filtered = allQuestions.filter(q => (q.subject || "").toLowerCase().includes(term));
                renderTest(filtered);
            });
        }
    };

    const loadResources = async () => {
        if (!page().includes("/jobseeker/interview_resources")) return;
        await requireRole("JOB_SEEKER");
        const allResources = await api("/api/interview-resources");
        const grid = qs("#resources-grid");

        const renderResources = (resources) => {
            grid.innerHTML = resources.length
                ? resources.map((resource) => `
                    <div class="col-md-6 col-lg-4">
                        <div class="card h-100 shadow-sm border-0">
                            <div class="card-body">
                                <span class="badge bg-${resource.type === "PDF" ? "danger" : "primary"} mb-3">${resource.type}</span>
                                <h5 class="card-title fw-semibold text-dark">${resource.title}</h5>
                                <p class="text-muted small">Uploaded by ${resource.uploadedByName}</p>
                                <a class="btn ${resource.type === "PDF" ? "btn-outline-danger" : "btn-outline-primary"} w-100 rounded-pill mt-2 fw-medium" href="${resource.link}" target="_blank">
                                    <i class="fa-solid ${resource.type === "PDF" ? "fa-file-pdf" : "fa-play-circle"} me-1"></i> Open Resource
                                </a>
                            </div>
                        </div>
                    </div>`).join("")
                : `<div class="col-12"><div class="alert alert-info border-0 shadow-sm">No interview resources found.</div></div>`;
        };

        renderResources(allResources);

        const filterInput = qs("#resourceFilter");
        if (filterInput && !filterInput.dataset.bound) {
            filterInput.dataset.bound = "true";
            filterInput.addEventListener("input", (e) => {
                const term = e.target.value.trim().toLowerCase();
                const filtered = allResources.filter(r => (r.title || "").toLowerCase().includes(term) || (r.type || "").toLowerCase().includes(term));
                renderResources(filtered);
            });
        }
    };

    const loadAppliedJobs = async () => {
        if (!page().includes("/jobseeker/applied_jobs")) return;
        await requireRole("JOB_SEEKER");
        const applications = await api("/api/applications/me");
        qs("#applied-jobs-list").innerHTML = applications.length
            ? applications.map((application) => `
                <tr>
                    <td>${application.jobTitle}</td>
                    <td>${application.companyName}</td>
                    <td>${new Date(application.appliedAt).toLocaleString()}</td>
                    <td><span class="badge bg-success">${application.status}</span></td>
                </tr>`).join("")
            : `<tr><td colspan="4" class="text-center text-muted py-4">You have not applied for any jobs yet.</td></tr>`;
    };

    const protectDashboards = () => {
        const path = page();
        if (path.includes("/jobseeker/dashboard")) requireRole("JOB_SEEKER");
        if (path.includes("/provider/dashboard")) requireRole("JOB_PROVIDER");
        if (path.includes("/expert/dashboard")) requireRole("SUBJECT_EXPERT");
    };

    const init = () => {
        wireLogout();
        wireRegister();
        wireLogin();
        wireAddJob();
        wireApplyJob();
        wireResumeUpload();
        wireQuestionForm();
        wireResourceForm();
        protectDashboards();
        loadJobs();
        loadProviderJobs();
        loadApplicants();
        loadMockTest();
        loadResources();
        loadAppliedJobs();
    };

    return { init };
})();

document.addEventListener("DOMContentLoaded", JobPortal.init);
