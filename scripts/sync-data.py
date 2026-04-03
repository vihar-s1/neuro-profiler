#!/usr/bin/env python3
"""
Neuro-Profiler Data Sync Script
Syncs JSON configuration files to the database via REST API

Usage:
    python sync-data.py list                  # List all config files
    python sync-data.py sync                  # Sync all files
    python sync-data.py sync adhd             # Sync specific assessment
    python sync-data.py status                # Check API health
    python sync-data.py seed                  # Seed all assessments with questions
"""

import os
import sys
import json
import requests
from pathlib import Path
from typing import List, Dict, Any, Optional

# Configuration
BASE_URL = os.getenv("API_BASE_URL", "http://localhost:22112/api")
CONFIG_PATH = Path(__file__).parent.parent / "config"
SYNC_ENDPOINT = f"{BASE_URL}/internal/sync"

# Assessment definitions for seeding
ASSESSMENTS = {
    "adhd": {
        "assessment": "adhd-assessment.json",
        "questions": "adhd.json",
        "answer_options": "likert-scale.json"
    },
    "anxiety": {
        "assessment": "anxiety-assessment.json",
        "questions": "anxiety.json",
        "answer_options": "likert-scale.json"
    },
    "autism": {
        "assessment": "autism-assessment.json",
        "questions": "autism.json",
        "answer_options": "likert-scale.json"
    },
    "bipolar": {
        "assessment": "bipolar.json",
        "questions": "bipolar.json",
        "answer_options": "yes-no.json"
    },
    "depression": {
        "assessment": "depression.json",
        "questions": "depression.json",
        "answer_options": "likert-scale.json"
    },
    "ptsd": {
        "assessment": "ptsd.json",
        "questions": "ptsd.json",
        "answer_options": "likert-scale.json"
    }
}

class Colors:
    """ANSI color codes for terminal output"""
    GREEN = '\033[92m'
    RED = '\033[91m'
    YELLOW = '\033[93m'
    BLUE = '\033[94m'
    RESET = '\033[0m'
    BOLD = '\033[1m'

def print_header(text: str):
    """Print formatted header"""
    print(f"\n{Colors.BOLD}{Colors.BLUE}{'='*60}{Colors.RESET}")
    print(f"{Colors.BOLD}{Colors.BLUE}{text.center(60)}{Colors.RESET}")
    print(f"{Colors.BOLD}{Colors.BLUE}{'='*60}{Colors.RESET}\n")

def print_success(text: str):
    """Print success message"""
    print(f"{Colors.GREEN}✓ {text}{Colors.RESET}")

def print_error(text: str):
    """Print error message"""
    print(f"{Colors.RED}✗ {text}{Colors.RESET}")

def print_warning(text: str):
    """Print warning message"""
    print(f"{Colors.YELLOW}⚠ {text}{Colors.RESET}")

def print_info(text: str):
    """Print info message"""
    print(f"{Colors.BLUE}ℹ {text}{Colors.RESET}")

def check_api_health() -> bool:
    """Check if the API is available"""
    try:
        response = requests.get(f"{BASE_URL}/health/live", timeout=5)
        return response.status_code == 200
    except requests.exceptions.RequestException:
        return False

def list_config_files() -> List[str]:
    """List all JSON config files"""
    files = []
    for category in ["assessments", "questions", "answer-options"]:
        category_path = CONFIG_PATH / category
        if category_path.exists():
            for file in category_path.glob("*.json"):
                files.append(f"{category}/{file.name}")
    return sorted(files)

def sync_file(file_path: str) -> Dict[str, Any]:
    """Sync a single file"""
    try:
        response = requests.post(
            f"{SYNC_ENDPOINT}/file",
            json={"filePath": file_path},
            timeout=30
        )
        response.raise_for_status()
        return response.json()
    except requests.exceptions.RequestException as e:
        return {
            "filePath": file_path,
            "status": "ERROR",
            "message": str(e),
            "recordsProcessed": 0
        }

def sync_all() -> List[Dict[str, Any]]:
    """Sync all files"""
    try:
        response = requests.post(
            f"{SYNC_ENDPOINT}/all",
            timeout=60
        )
        response.raise_for_status()
        return response.json()
    except requests.exceptions.RequestException as e:
        print_error(f"Failed to sync all files: {e}")
        return []

def sync_assessment(assessment_name: str) -> List[Dict[str, Any]]:
    """Sync a specific assessment with its questions and answer options"""
    if assessment_name not in ASSESSMENTS:
        print_error(f"Unknown assessment: {assessment_name}")
        print_info(f"Available: {', '.join(ASSESSMENTS.keys())}")
        return []

    config = ASSESSMENTS[assessment_name]
    results = []

    # Sync assessment
    assessment_file = f"assessments/{config['assessment']}"
    print_info(f"Syncing: {assessment_file}")
    results.append(sync_file(assessment_file))

    # Sync questions
    questions_file = f"questions/{config['questions']}"
    print_info(f"Syncing: {questions_file}")
    results.append(sync_file(questions_file))

    # Sync answer options
    options_file = f"answer-options/{config['answer_options']}"
    print_info(f"Syncing: {options_file}")
    results.append(sync_file(options_file))

    return results

def seed_all_assessments() -> List[Dict[str, Any]]:
    """Seed all assessments with their questions and answer options"""
    print_info("Seeding all assessments...")
    all_results = []

    for assessment_name in ASSESSMENTS.keys():
        print_header(f"Seeding: {assessment_name.upper()}")
        results = sync_assessment(assessment_name)
        all_results.extend(results)

    return all_results

def show_status(results: List[Dict[str, Any]]):
    """Display sync results"""
    if not results:
        print_warning("No results to display")
        return

    success_count = sum(1 for r in results if r.get("status") == "SUCCESS")
    error_count = sum(1 for r in results if r.get("status") == "ERROR")
    total_records = sum(r.get("recordsProcessed", 0) for r in results)

    print_header("Sync Results")

    for result in results:
        status = result.get("status", "UNKNOWN")
        file_path = result.get("filePath", "unknown")
        message = result.get("message", "No message")
        records = result.get("recordsProcessed", 0)

        if status == "SUCCESS":
            print_success(f"{file_path}: {message} ({records} records)")
        else:
            print_error(f"{file_path}: {message}")

    print(f"\n{Colors.BOLD}Summary:{Colors.RESET}")
    print(f"  Total files: {len(results)}")
    print(f"  Successful: {Colors.GREEN}{success_count}{Colors.RESET}")
    print(f"  Failed: {Colors.RED}{error_count}{Colors.RESET}")
    print(f"  Total records processed: {Colors.BOLD}{total_records}{Colors.RESET}")

def main():
    """Main entry point"""
    import argparse

    parser = argparse.ArgumentParser(
        description="Neuro-Profiler Data Sync Tool",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  %(prog)s list              List all configuration files
  %(prog)s sync              Sync all files
  %(prog)s sync adhd         Sync specific assessment
  %(prog)s seed              Seed all assessments
  %(prog)s status            Check API health
        """
    )

    parser.add_argument(
        "command",
        choices=["list", "sync", "seed", "status"],
        help="Command to execute"
    )

    parser.add_argument(
        "target",
        nargs="?",
        help="Specific assessment to sync (e.g., adhd, anxiety, autism, bipolar, depression, ptsd)"
    )

    args = parser.parse_args()

    print_header("Neuro-Profiler Data Sync Tool")

    # Check API health
    print_info("Checking API health...")
    if not check_api_health():
        print_error(f"Cannot connect to API at {BASE_URL}")
        print_info("Make sure the application is running and accessible")
        sys.exit(1)
    print_success("API is available")

    if args.command == "list":
        files = list_config_files()
        print_info(f"Found {len(files)} configuration files:")
        for file in files:
            print(f"  - {file}")

    elif args.command == "sync":
        if args.target and args.target in ASSESSMENTS:
            print_info(f"Syncing assessment: {args.target}")
            results = sync_assessment(args.target)
        else:
            print_info("Syncing all configuration files...")
            results = sync_all()

        show_status(results)

    elif args.command == "seed":
        results = seed_all_assessments()
        show_status(results)

    elif args.command == "status":
        print_info("API Health Check")
        try:
            health_response = requests.get(f"{BASE_URL}/health", timeout=5)
            print_success(f"Health endpoint: {health_response.status_code}")
        except:
            print_warning("Health endpoint not available")

        # List files
        files = list_config_files()
        print_info(f"Configuration files available: {len(files)}")
        for file in files:
            print(f"  - {file}")

if __name__ == "__main__":
    main()
