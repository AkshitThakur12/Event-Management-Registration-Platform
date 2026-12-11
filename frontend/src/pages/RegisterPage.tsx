import { ChangeEvent, FormEvent, useState } from "react";
import { Building2, CalendarDays, ImagePlus, Loader2, Upload } from "lucide-react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { useAuth } from "@/context/AuthContext";
import { extractApiErrorMessage } from "@/lib/api";

const CLOUDINARY_CLOUD_NAME = import.meta.env.VITE_CLOUDINARY_CLOUD_NAME;
const CLOUDINARY_UPLOAD_PRESET = import.meta.env.VITE_CLOUDINARY_UPLOAD_PRESET;

export function RegisterPage() {
  const { isAuthenticated, register } = useAuth();
  const navigate = useNavigate();

  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [password, setPassword] = useState("");
  const [description, setDescription] = useState("");
  const [logoUrl, setLogoUrl] = useState("");

  const [uploadingLogo, setUploadingLogo] = useState(false);
  const [uploadNotice, setUploadNotice] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />;
  }

  async function handleCloudinaryUpload(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (!file) return;

    if (!CLOUDINARY_CLOUD_NAME || !CLOUDINARY_UPLOAD_PRESET) {
      setUploadNotice(
        "Cloudinary env vars (VITE_CLOUDINARY_CLOUD_NAME / VITE_CLOUDINARY_UPLOAD_PRESET) are not configured. Paste an image URL directly below."
      );
      event.target.value = "";
      return;
    }

    setUploadingLogo(true);
    setUploadNotice(null);
    setError(null);

    try {
      const formData = new FormData();
      formData.append("file", file);
      formData.append("upload_preset", CLOUDINARY_UPLOAD_PRESET);

      const response = await fetch(
        `https://api.cloudinary.com/v1_1/${CLOUDINARY_CLOUD_NAME}/image/upload`,
        {
          method: "POST",
          body: formData,
        }
      );

      if (!response.ok) {
        throw new Error("Cloudinary upload failed");
      }

      const data = (await response.json()) as { secure_url?: string };
      if (!data.secure_url) {
        throw new Error("Cloudinary did not return an image URL");
      }

      setLogoUrl(data.secure_url);
      setUploadNotice("Logo uploaded to Cloudinary.");
    } catch (err) {
      setUploadNotice(
        err instanceof Error ? err.message : "Could not upload image. You can still paste a logo URL."
      );
    } finally {
      setUploadingLogo(false);
    }
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError(null);

    try {
      await register({
        name,
        email,
        password,
        phone: phone.trim() || undefined,
        description: description.trim() || undefined,
        logoUrl: logoUrl.trim() || undefined,
      });
      navigate("/dashboard", { replace: true });
    } catch (err) {
      setError(extractApiErrorMessage(err, "Registration failed. Please verify your details."));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen flex-col justify-center bg-gradient-to-br from-slate-50 via-indigo-50/40 to-slate-100 px-4 py-10">
      <div className="mx-auto w-full max-w-2xl space-y-6">
        <div className="flex flex-col items-center text-center">
          <div className="mb-3 flex h-11 w-11 items-center justify-center rounded-xl bg-primary text-primary-foreground shadow-sm">
            <CalendarDays className="h-6 w-6" />
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-slate-900">
            Register Your Organization
          </h1>
          <p className="text-sm text-muted-foreground">
            Create an organizer profile to host events and manage registrations.
          </p>
        </div>

        <div className="grid gap-3 sm:grid-cols-2">
          <Link to="/register" className="rounded-lg border-2 border-primary bg-primary/5 p-4 shadow-sm">
            <p className="font-semibold text-primary">I am an Organizer</p>
            <p className="mt-1 text-xs text-muted-foreground">Create events, tickets, landing pages, and manage attendees.</p>
          </Link>
          <Link to="/visitor" className="rounded-lg border bg-white p-4 shadow-sm transition-colors hover:border-primary">
            <p className="font-semibold">I am a Visitor</p>
            <p className="mt-1 text-xs text-muted-foreground">Find an event using its shared link and register without an account.</p>
          </Link>
        </div>

        <Card className="shadow-md">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Building2 className="h-5 w-5 text-primary" />
              Organization Details
            </CardTitle>
            <CardDescription>
              Fields marked with * are required. You can update branding details later.
            </CardDescription>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit} className="space-y-4">
              <div className="grid gap-4 sm:grid-cols-2">
                <div className="space-y-1.5">
                  <Label htmlFor="reg-name">Organization Name *</Label>
                  <Input
                    id="reg-name"
                    required
                    placeholder="Acme Events"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                  />
                </div>

                <div className="space-y-1.5">
                  <Label htmlFor="reg-email">Work Email *</Label>
                  <Input
                    id="reg-email"
                    type="email"
                    required
                    autoComplete="email"
                    placeholder="events@acme.com"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                  />
                </div>

                <div className="space-y-1.5">
                  <Label htmlFor="reg-phone">Phone Number</Label>
                  <Input
                    id="reg-phone"
                    type="tel"
                    placeholder="+1 555 0100"
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                  />
                </div>

                <div className="space-y-1.5">
                  <Label htmlFor="reg-password">Password *</Label>
                  <Input
                    id="reg-password"
                    type="password"
                    required
                    minLength={8}
                    autoComplete="new-password"
                    placeholder="Minimum 8 characters"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="reg-description">Organization Description</Label>
                <Textarea
                  id="reg-description"
                  rows={3}
                  placeholder="Tell attendees about your organization, workshops, or conferences..."
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                />
              </div>

              <div className="space-y-2 rounded-lg border bg-muted/30 p-4">
                <Label htmlFor="reg-logo-url">Organization Logo URL or Cloudinary Upload</Label>
                <div className="flex flex-col gap-2 sm:flex-row">
                  <Input
                    id="reg-logo-url"
                    type="url"
                    placeholder="https://res.cloudinary.com/.../logo.png"
                    value={logoUrl}
                    onChange={(e) => setLogoUrl(e.target.value)}
                  />
                  <label className="inline-flex shrink-0 cursor-pointer items-center justify-center gap-2 rounded-md border border-input bg-background px-4 py-2 text-sm font-medium shadow-sm transition-colors hover:bg-accent hover:text-accent-foreground">
                    {uploadingLogo ? (
                      <>
                        <Loader2 className="h-4 w-4 animate-spin" />
                        Uploading...
                      </>
                    ) : (
                      <>
                        <Upload className="h-4 w-4" />
                        Upload Logo
                      </>
                    )}
                    <input
                      type="file"
                      accept="image/*"
                      className="hidden"
                      disabled={uploadingLogo}
                      onChange={handleCloudinaryUpload}
                    />
                  </label>
                </div>

                {uploadNotice && (
                  <p className="text-xs text-muted-foreground">{uploadNotice}</p>
                )}

                {logoUrl && (
                  <div className="flex items-center gap-3 pt-1">
                    <img
                      src={logoUrl}
                      alt="Organization logo preview"
                      className="h-12 w-12 rounded-md border bg-white object-cover"
                    />
                    <span className="flex items-center gap-1.5 text-xs text-muted-foreground">
                      <ImagePlus className="h-3.5 w-3.5" />
                      Logo preview loaded
                    </span>
                  </div>
                )}
              </div>

              {error && (
                <div
                  role="alert"
                  className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive"
                >
                  {error}
                </div>
              )}

              <Button type="submit" className="w-full" disabled={loading || uploadingLogo}>
                {loading ? "Creating Organization..." : "Create Organization Account"}
              </Button>
            </form>

            <p className="mt-5 text-center text-sm text-muted-foreground">
              Already registered?{" "}
              <Link to="/login" className="font-medium text-primary hover:underline">
                Sign in
              </Link>
            </p>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
