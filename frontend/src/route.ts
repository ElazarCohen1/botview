import {wrap} from 'svelte-spa-router/wrap';
import {auth} from './lib/stores.svelte'

import Login from './pages/Login.svelte';
import Dashboard from './pages/Dashboard.svelte';
import Repositories from './pages/Repositories.svelte';
import PullRequests from './pages/PullRequests.svelte';
import Settings from './pages/Settings.svelte';
import Reviews from "./pages/Reviews.svelte";
import ReviewDetail from "./pages/ReviewDetail.svelte";
import PullRequestDetail from "./pages/PullRequestDetail.svelte";

const requireAuth = () => auth.isConnected;

const guarded = (component: any) =>
    wrap({component, conditions: [requireAuth]});

export const routes = {
    '/login': Login,
    '/': guarded(Dashboard),
    '/repositories': guarded(Repositories),
    '/pull-requests': guarded(PullRequests),
    '/reviews': guarded(Reviews),
    '/reviews/:id': guarded(ReviewDetail),
    '/settings': guarded(Settings),
    '/pull-requests/:id': guarded(PullRequestDetail),
    '*': guarded(Dashboard),
};