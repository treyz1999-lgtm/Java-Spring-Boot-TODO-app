# Multi-stage build for React frontend
# Stage 1: Build
FROM node:22-alpine AS builder

WORKDIR /build

# Copy all source and config files
COPY . .

# Install dependencies
RUN npm ci

# Build application
RUN npm run build

# Stage 2: Runtime
FROM nginx:alpine

# Copy nginx config
RUN rm -rf /etc/nginx/conf.d/*
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy built application from builder
COPY --from=builder /build/dist /usr/share/nginx/html

# Expose port
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost/index.html || exit 1

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
