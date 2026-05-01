#!/bin/bash
# ==================================================================================================
# Psyche Deployment Script
# Automates Docker and Kubernetes deployment
# ==================================================================================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_NAME="psyche"
NAMESPACE="${NAMESPACE:-psyche}"
DOCKER_IMAGE="${DOCKER_IMAGE:-psyche/psyche}"
DOCKER_TAG="${DOCKER_TAG:-latest}"

# ==================================================================================================
# Helper Functions
# ==================================================================================================

log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

check_command() {
    if ! command -v "$1" &> /dev/null; then
        log_error "$1 is required but not installed."
        exit 1
    fi
}

# ==================================================================================================
# Docker Functions
# ==================================================================================================

build_docker() {
    log_info "Building Docker image: ${DOCKER_IMAGE}:${DOCKER_TAG}"
    docker build -t "${DOCKER_IMAGE}:${DOCKER_TAG}" "${SCRIPT_DIR}"
    log_success "Docker image built successfully"
}

push_docker() {
    log_info "Pushing Docker image to registry"
    docker push "${DOCKER_IMAGE}:${DOCKER_TAG}"
    log_success "Docker image pushed successfully"
}

run_docker_local() {
    log_info "Starting PostgreSQL container"
    docker run -d \
        --name "${PROJECT_NAME}-db" \
        -e POSTGRES_USER=admin \
        -e POSTGRES_PASSWORD=admin \
        -e POSTGRES_DB=psyche \
        -p 5432:5432 \
        postgres:16.10-alpine || true
    
    log_info "Waiting for PostgreSQL to be ready..."
    for i in $(seq 1 30); do
        if docker exec "${PROJECT_NAME}-db" pg_isready -U admin -d psyche &>/dev/null; then
            break
        fi
        sleep 2
    done
    
    log_info "Starting Psyche container"
    docker run -d \
        --name "${PROJECT_NAME}-app" \
        -e POSTGRES_HOST=host.docker.internal \
        -e POSTGRES_PORT=5432 \
        -e POSTGRES_USERNAME=admin \
        -e POSTGRES_PASSWORD=admin \
        -e POSTGRES_DB=psyche \
        -p 8080:22112 \
        "${DOCKER_IMAGE}:${DOCKER_TAG}" || {
            log_error "Failed to start application container"
            exit 1
        }
    
    log_success "Application started successfully"
    log_info "Access the application at: http://localhost:22112/api"
    log_info "Health check: http://localhost:22112/api/health"
}

stop_docker_local() {
    log_info "Stopping Docker containers"
    docker stop "${PROJECT_NAME}-app" 2>/dev/null || true
    docker stop "${PROJECT_NAME}-db" 2>/dev/null || true
    docker rm "${PROJECT_NAME}-app" 2>/dev/null || true
    docker rm "${PROJECT_NAME}-db" 2>/dev/null || true
    log_success "Docker containers stopped"
}

# ==================================================================================================
# Kubernetes Functions
# ==================================================================================================

deploy_k8s() {
    check_command kubectl
    check_command helm
    
    log_info "Creating namespace: ${NAMESPACE}"
    kubectl create namespace "${NAMESPACE}" --dry-run=client -o yaml | kubectl apply -f -
    
    log_info "Deploying PostgreSQL"
    helm upgrade --install postgres "${SCRIPT_DIR}/k8s/postgres" \
        --namespace "${NAMESPACE}" \
        --set auth.password=admin \
        --set persistence.enabled=true \
        --wait --timeout 5m
    
    log_info "Deploying Psyche"
    helm upgrade --install "${PROJECT_NAME}" "${SCRIPT_DIR}/k8s/${PROJECT_NAME}" \
        --namespace "${NAMESPACE}" \
        --set image.tag="${DOCKER_TAG}" \
        --set image.repository="${DOCKER_IMAGE}" \
        --set env.POSTGRES_HOST=postgres-svc \
        --set env.POSTGRES_PASSWORD=admin \
        --wait --timeout 5m
    
    log_success "Deployment completed successfully"
    
    # Get service URL
    log_info "Getting service information..."
    kubectl get svc -n "${NAMESPACE}"
    
    # Port forward for local access
    log_info "Setting up port forwarding..."
    log_info "Access the application at: http://localhost:22112"
    kubectl port-forward -n "${NAMESPACE}" svc/${PROJECT_NAME}-svc 8080:80 &
}

undeploy_k8s() {
    check_command kubectl
    check_command helm
    
    log_info "Undeploying Psyche"
    helm uninstall "${PROJECT_NAME}" --namespace "${NAMESPACE}" 2>/dev/null || true
    
    log_info "Undeploying PostgreSQL"
    helm uninstall postgres --namespace "${NAMESPACE}" 2>/dev/null || true
    
    log_info "Deleting namespace"
    kubectl delete namespace "${NAMESPACE}" --ignore-not-found=true
    
    log_success "Undeployment completed"
}

status_k8s() {
    check_command kubectl
    
    log_info "Getting deployment status..."
    kubectl get deployments -n "${NAMESPACE}"
    kubectl get pods -n "${NAMESPACE}"
    kubectl get svc -n "${NAMESPACE}"
    kubectl get pvc -n "${NAMESPACE}"
}

# ==================================================================================================
# Main Script
# ==================================================================================================

show_help() {
    cat << EOF
Psyche Deployment Script

Usage: $(basename "$0") [command]

Commands:
    build           Build Docker image
    push            Push Docker image to registry
    run             Run locally with Docker (app + postgres)
    stop            Stop local Docker containers
    deploy          Deploy to Kubernetes
    undeploy        Remove from Kubernetes
    status          Show Kubernetes deployment status
    help            Show this help message

Examples:
    $(basename "$0") build
    $(basename "$0") run
    $(basename "$0") deploy

Environment Variables:
    NAMESPACE       Kubernetes namespace (default: psyche)
    DOCKER_IMAGE    Docker image name (default: psyche/psyche)
    DOCKER_TAG      Docker image tag (default: latest)

EOF
}

main() {
    case "${1:-help}" in
        build)
            check_command docker
            build_docker
            ;;
        push)
            check_command docker
            push_docker
            ;;
        run)
            check_command docker
            build_docker
            run_docker_local
            ;;
        stop)
            stop_docker_local
            ;;
        deploy)
            deploy_k8s
            ;;
        undeploy)
            undeploy_k8s
            ;;
        status)
            status_k8s
            ;;
        help|--help|-h)
            show_help
            ;;
        *)
            log_error "Unknown command: $1"
            show_help
            exit 1
            ;;
    esac
}

main "$@"
