import http from "k6/http";
import { check, sleep } from "k6";

const baseUrl = __ENV.BASE_URL || "http://localhost:8080";

export const options = {
  scenarios: {
    movie_browsing: {
      executor: "ramping-vus",
      startVUs: 0,
      stages: [
        { duration: "15s", target: 20 },
        { duration: "30s", target: 50 },
        { duration: "15s", target: 100 },
        { duration: "30s", target: 100 },
        { duration: "15s", target: 0 },
      ],
      gracefulRampDown: "10s",
    },
  },
  thresholds: {
    http_req_failed: ["rate<0.01"],
    http_req_duration: ["p(95)<300", "p(99)<800"],
    checks: ["rate>0.99"],
  },
};

export default function () {
  const status = Math.random() < 0.7 ? "now_showing" : "coming_soon";
  const path = Math.random() < 0.6
    ? "/api/mobile/movies?page=0&size=20"
    : `/api/mobile/movies/status/${status}?page=0&size=20`;

  const response = http.get(`${baseUrl}${path}`, {
    tags: { endpoint: path.includes("/status/") ? "movies_by_status" : "movies" },
  });

  check(response, {
    "status is 200": (result) => result.status === 200,
    "response is paginated": (result) => {
      try {
        const body = result.json();
        return Array.isArray(body.items)
          && Number.isInteger(body.page)
          && typeof body.totalItems === "number";
      } catch {
        return false;
      }
    },
  });

  sleep(Math.random() * 0.8 + 0.2);
}
