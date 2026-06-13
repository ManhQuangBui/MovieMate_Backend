import http from "k6/http";
import { check } from "k6";

const baseUrl = __ENV.BASE_URL || "http://localhost:8080";
const email = __ENV.USER_EMAIL;
const password = __ENV.USER_PASSWORD;

export const options = {
  scenarios: {
    login: {
      executor: "constant-arrival-rate",
      rate: 10,
      timeUnit: "1s",
      duration: "30s",
      preAllocatedVUs: 10,
      maxVUs: 30,
    },
  },
  thresholds: {
    http_req_failed: ["rate<0.01"],
    http_req_duration: ["p(95)<800"],
    checks: ["rate>0.99"],
  },
};

export function setup() {
  if (!email || !password) {
    throw new Error("USER_EMAIL and USER_PASSWORD are required");
  }
}

export default function () {
  const response = http.post(
    `${baseUrl}/api/mobile/auth/login`,
    JSON.stringify({ email, password }),
    { headers: { "Content-Type": "application/json" } },
  );

  check(response, {
    "status is 200": (result) => result.status === 200,
    "access token is returned": (result) => {
      try {
        return typeof result.json("accessToken") === "string";
      } catch {
        return false;
      }
    },
  });
}
