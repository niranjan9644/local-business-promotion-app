import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:3000';

export const options = {
  scenarios: {
    baseline: {
      executor: 'constant-vus',
      vus: 100,
      duration: '1m',
    },
  },
  thresholds: {
    http_req_duration: ['p(95)<2000', 'p(99)<4000'],
    http_req_failed: ['rate<0.05'],
  },
};

export default function () {
  const routes = ['/', '/explore', '/deals', '/categories', '/search?q=coffee', '/api/businesses?lat=13.0827&lng=80.2707&radiusKm=60', '/api/offers'];
  for (const r of routes) {
    const res = http.get(`${BASE_URL}${r}`);
    check(res, { 'status ok or controlled': (x) => x.status === 200 || x.status === 404 });
  }
  sleep(0.5);
}
