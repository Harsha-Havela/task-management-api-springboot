#!/usr/bin/env python3
"""
NGINX Rate Limit Test Script
Tests concurrent requests to verify NGINX rate limiting (5 req/sec + burst 5)
Expected: Some requests should receive HTTP 429 (Too Many Requests)
"""

import urllib.request
import urllib.error
import getpass
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
from collections import Counter

# Configuration
TEST_URL = "http://localhost:8080/api/tasks/1"
TOTAL_REQUESTS = 11
MAX_WORKERS = 11
REQUEST_TIMEOUT = 10  # seconds

def make_request(request_id, token):
    """
    Send a single GET request with JWT authentication.
    Returns tuple: (request_id, status_code, error_message)
    """
    try:
        req = urllib.request.Request(TEST_URL)
        req.add_header('Authorization', f'Bearer {token}')
        req.add_header('Accept', 'application/json')
        
        with urllib.request.urlopen(req, timeout=REQUEST_TIMEOUT) as response:
            status = response.getcode()
            return (request_id, status, None)
            
    except urllib.error.HTTPError as e:
        # HTTP error responses (401, 429, 404, etc.)
        return (request_id, e.code, str(e.reason))
        
    except urllib.error.URLError as e:
        # Connection errors, timeout, etc.
        return (request_id, 0, f"Connection error: {e.reason}")
        
    except Exception as e:
        # Any other unexpected errors
        return (request_id, 0, f"Unexpected error: {str(e)}")

def print_separator():
    """Print a visual separator line."""
    print("=" * 70)

def main():
    print_separator()
    print("NGINX RATE LIMIT TEST")
    print("Testing URL:", TEST_URL)
    print("Total requests:", TOTAL_REQUESTS)
    print("Concurrent workers:", MAX_WORKERS)
    print("Expected rate limit: 5 req/sec + burst 5 → HTTP 429 on excess")
    print_separator()
    print()
    
    # Get JWT token securely (hidden input)
    token = getpass.getpass("Enter JWT Bearer Token (hidden): ").strip()
    
    if not token:
        print("\n❌ ERROR: Token cannot be empty")
        return
    
    print(f"\n✓ Token received ({len(token)} characters)")
    print(f"\nSending {TOTAL_REQUESTS} concurrent requests...")
    print_separator()
    
    # Store results
    results = []
    start_time = time.time()
    
    # Execute concurrent requests
    with ThreadPoolExecutor(max_workers=MAX_WORKERS) as executor:
        # Submit all requests
        futures = {
            executor.submit(make_request, i+1, token): i+1 
            for i in range(TOTAL_REQUESTS)
        }
        
        # Collect results as they complete
        for future in as_completed(futures):
            request_id, status, error = future.result()
            results.append((request_id, status, error))
            
            # Print individual result
            if status == 200:
                print(f"Request #{request_id:2d}: HTTP {status} ✓ OK")
            elif status == 429:
                print(f"Request #{request_id:2d}: HTTP {status} ⚠ RATE LIMITED")
            elif status == 401:
                print(f"Request #{request_id:2d}: HTTP {status} ✗ UNAUTHORIZED")
            elif status == 404:
                print(f"Request #{request_id:2d}: HTTP {status} ✗ NOT FOUND")
            elif status == 403:
                print(f"Request #{request_id:2d}: HTTP {status} ✗ FORBIDDEN")
            elif status == 0:
                print(f"Request #{request_id:2d}: ✗ {error}")
            else:
                print(f"Request #{request_id:2d}: HTTP {status} - {error or 'Unknown'}")
    
    elapsed_time = time.time() - start_time
    
    # Analyze results
    print_separator()
    print(f"\nAll requests completed in {elapsed_time:.2f} seconds")
    print_separator()
    
    # Count status codes
    status_counts = Counter(status for _, status, _ in results)
    
    # Summary
    print("\n📊 SUMMARY:")
    print(f"  Total requests:        {TOTAL_REQUESTS}")
    print(f"  HTTP 200 (OK):         {status_counts.get(200, 0)}")
    print(f"  HTTP 429 (Rate limit): {status_counts.get(429, 0)}")
    print(f"  HTTP 401 (Unauthorized): {status_counts.get(401, 0)}")
    print(f"  HTTP 404 (Not found):  {status_counts.get(404, 0)}")
    print(f"  HTTP 403 (Forbidden):  {status_counts.get(403, 0)}")
    print(f"  Connection errors:     {status_counts.get(0, 0)}")
    
    # Other status codes
    other_statuses = {k: v for k, v in status_counts.items() 
                     if k not in [0, 200, 401, 403, 404, 429]}
    if other_statuses:
        print(f"  Other HTTP codes:      {dict(other_statuses)}")
    
    print_separator()
    
    # Final verdict
    print("\n🎯 FINAL RESULT:")
    
    rate_limit_count = status_counts.get(429, 0)
    auth_errors = status_counts.get(401, 0)
    connection_errors = status_counts.get(0, 0)
    success_count = status_counts.get(200, 0)
    
    if auth_errors > 0:
        print("❌ INCONCLUSIVE: Authentication failed (HTTP 401)")
        print("   → Verify the JWT token is valid and not expired")
        print("   → Get a fresh token by logging in again")
        
    elif connection_errors > 0:
        print("❌ INCONCLUSIVE: Connection errors occurred")
        print("   → Verify NGINX is running on port 8080")
        print("   → Verify Spring Boot backend is running on port 8081")
        print("   → Check if the endpoint exists")
        
    elif rate_limit_count > 0:
        print(f"✅ PASS: Rate limiting is working!")
        print(f"   → {rate_limit_count} requests received HTTP 429 (rate limited)")
        print(f"   → {success_count} requests received HTTP 200 (allowed)")
        percentage = (rate_limit_count / TOTAL_REQUESTS) * 100
        print(f"   → {percentage:.1f}% of requests were rate limited")
        
    elif success_count == TOTAL_REQUESTS:
        print("⚠ INCONCLUSIVE: All requests succeeded (HTTP 200)")
        print("   → Rate limiting was NOT triggered")
        print("   → Possible reasons:")
        print("     1. NGINX rate limit is not configured")
        print("     2. Rate limit threshold is too high")
        print("     3. Requests were not concurrent enough")
        print("     4. NGINX is bypassed (direct backend access)")
        
    else:
        print("⚠ INCONCLUSIVE: Unexpected response pattern")
        print("   → Review individual request results above")
    
    print_separator()

if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n\n⚠ Test interrupted by user")
    except Exception as e:
        print(f"\n\n❌ Fatal error: {e}")
