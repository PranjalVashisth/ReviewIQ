const API_BASE_URL = window.location.hostname === "localhost"
    ? "http://localhost:8080"
    : `${window.location.protocol}//${window.location.hostname}:8080`;

const reviewForm = document.getElementById("reviewForm");
const formMessage = document.getElementById("formMessage");
const jobsList = document.getElementById("jobsList");
const template = document.getElementById("jobCardTemplate");
const refreshButton = document.getElementById("refreshButton");

const queuedCount = document.getElementById("queuedCount");
const completedCount = document.getElementById("completedCount");
const failedCount = document.getElementById("failedCount");

async function fetchReviews() {
    const response = await fetch(`${API_BASE_URL}/api/v1/reviews`);
    if (!response.ok) {
        throw new Error("Unable to load review jobs.");
    }

    return response.json();
}

async function createReview(payload) {
    const response = await fetch(`${API_BASE_URL}/api/v1/reviews`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        throw new Error("Failed to create review job.");
    }

    return response.json();
}

async function retryReview(id) {
    const response = await fetch(`${API_BASE_URL}/api/v1/reviews/${id}/retry`, {
        method: "POST"
    });

    if (!response.ok) {
        throw new Error("Retry request failed.");
    }

    return response.json();
}

function renderCounters(jobs) {
    const queued = jobs.filter((job) => job.status === "QUEUED" || job.status === "PROCESSING").length;
    const completed = jobs.filter((job) => job.status === "COMPLETED").length;
    const failed = jobs.filter((job) => job.status === "FAILED").length;

    queuedCount.textContent = String(queued);
    completedCount.textContent = String(completed);
    failedCount.textContent = String(failed);
}

function renderJobs(jobs) {
    jobsList.innerHTML = "";

    if (!jobs.length) {
        jobsList.innerHTML = `<div class="job-card"><p class="job-summary">No review jobs yet. Submit one to start the pipeline.</p></div>`;
        renderCounters([]);
        return;
    }

    renderCounters(jobs);

    jobs.forEach((job) => {
        const node = template.content.cloneNode(true);

        node.querySelector(".job-title").textContent = `${job.repositoryName} · ${job.branchName}`;
        node.querySelector(".job-meta").textContent = `${job.language.toUpperCase()} · attempts ${job.attempts} · updated ${new Date(job.updatedAt).toLocaleString()}`;
        node.querySelector(".job-summary").textContent = job.reviewSummary || "Awaiting worker output.";
        node.querySelector(".job-failure").textContent = job.failureReason || "";
        node.querySelector(".job-id").textContent = `Job ${job.id}`;

        const status = node.querySelector(".job-status");
        status.textContent = job.status;
        status.classList.add(`status-${job.status}`);

        const retryButton = node.querySelector(".retry-button");
        retryButton.disabled = job.status !== "FAILED";
        retryButton.addEventListener("click", async () => {
            retryButton.disabled = true;
            retryButton.textContent = "Retrying...";

            try {
                await retryReview(job.id);
                formMessage.textContent = "Retry queued successfully.";
                await refresh();
            } catch (error) {
                formMessage.textContent = error.message;
                retryButton.disabled = false;
                retryButton.textContent = "Retry";
            }
        });

        jobsList.appendChild(node);
    });
}

async function refresh() {
    try {
        const jobs = await fetchReviews();
        renderJobs(jobs);
    } catch (error) {
        jobsList.innerHTML = `<div class="job-card"><p class="job-failure">${error.message}</p></div>`;
    }
}

reviewForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    formMessage.textContent = "Submitting review job...";

    const formData = new FormData(reviewForm);
    const payload = Object.fromEntries(formData.entries());

    try {
        const job = await createReview(payload);
        formMessage.textContent = `Queued review job ${job.id}.`;
        await refresh();
    } catch (error) {
        formMessage.textContent = error.message;
    }
});

refreshButton.addEventListener("click", refresh);

refresh();
setInterval(refresh, 7000);
