FROM nginx:1.27-alpine

COPY conf.d/*.conf /etc/nginx/conf.d/

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]